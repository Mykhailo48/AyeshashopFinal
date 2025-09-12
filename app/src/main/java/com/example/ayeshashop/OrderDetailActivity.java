package com.example.ayeshashop;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER_ID = "order_id";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_order_detail);

        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar()!=null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Order Details");
        }
        tb.setNavigationOnClickListener(v -> finish());

        String id = getIntent().getStringExtra(EXTRA_ORDER_ID);
        OrderStore.Order order = OrderStore.get(this).getById(id);
        if (order == null) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault());

        ((TextView) findViewById(R.id.tvOrderId)).setText(order.id);
        ((TextView) findViewById(R.id.tvDate)).setText(df.format(new Date(order.dateMs)));
        ((TextView) findViewById(R.id.tvTotal)).setText(String.format(Locale.getDefault(), "$%.2f", order.total));

        ((TextView) findViewById(R.id.tvName)).setText(order.name.isEmpty() ? "—" : order.name);
        ((TextView) findViewById(R.id.tvAddress)).setText(order.address.isEmpty() ? "—" : order.address);
        ((TextView) findViewById(R.id.tvPhone)).setText(order.phone.isEmpty() ? "—" : order.phone);
        ((TextView) findViewById(R.id.tvEmail)).setText(order.email.isEmpty() ? "—" : order.email);

        List<String> lines = new ArrayList<>();
        for (OrderStore.OrderItem it : order.items) {
            double line = it.price * it.qty;
            lines.add(it.qty + " × " + it.name + " @ $" +
                    String.format(Locale.getDefault(),"%.2f", it.price) +
                    " = $" + String.format(Locale.getDefault(),"%.2f", line));
        }
        ListView lv = findViewById(R.id.listItems);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lines));
    }
}
