package com.example.ayeshashop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryActivity extends AppCompatActivity {

    private Spinner spRange;          // optional (if present in layout)
    private ListView list;
    private final String[] RANGES = {"Last 30 days", "Last 3 months", "Last 6 months", "All time"};

    private List<OrderStore.Order> current = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_order_history);

        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Orders");
        }
        tb.setNavigationOnClickListener(v -> finish());

        spRange = findViewById(R.id.spRange); // may be null if your layout doesn't have it
        list = findViewById(R.id.listOrders);

        if (spRange != null) {
            ArrayAdapter<String> sa = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, RANGES);
            spRange.setAdapter(sa);
            spRange.setSelection(2);
            spRange.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int pos, long id) { loadForRange(pos); }
                @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
            loadForRange(2);
        } else {
            // Fallback: default to 6 months if Spinner not present
            loadForRange(2);
        }

        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= current.size()) return;
            String orderId = current.get(position).id;
            Intent i = new Intent(this, OrderDetailActivity.class);
            i.putExtra("order_id", orderId);
            startActivity(i);
        });
    }

    private void loadForRange(int rangeIdx) {
        switch (rangeIdx) {
            case 0: current = OrderStore.get(this).listWithinDays(30); break;
            case 1: current = OrderStore.get(this).listWithinMonths(3); break;
            case 2: current = OrderStore.get(this).listWithinMonths(6); break;
            default: current = OrderStore.get(this).listAll(); break;
        }

        SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault());
        List<String> rows = new ArrayList<>();
        if (current.isEmpty()) {
            rows.add("No orders for the selected period.");
        } else {
            for (OrderStore.Order o : current) {
                rows.add(df.format(new Date(o.dateMs)) + " — $" +
                        String.format(Locale.getDefault(), "%.2f", o.total));
            }
        }
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));

        if (getSupportActionBar() != null) {
            String subtitle = (rangeIdx>=0 && rangeIdx<RANGES.length ? RANGES[rangeIdx] : "Orders")
                    + " • " + (current.isEmpty() ? "0" : String.valueOf(current.size())) + " orders";
            getSupportActionBar().setSubtitle(subtitle);
        }
    }
}
