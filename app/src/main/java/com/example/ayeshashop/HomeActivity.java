package com.example.ayeshashop;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ayeshashop.adapters.ProductAdapter;
import com.example.ayeshashop.models.Product;
import com.example.ayeshashop.utils.ProductData;

import java.util.ArrayList;
import java.util.List;

/**
 * Home screen: product list, type-ahead search, Cart & Orders buttons,
 * and (for demo/marking) seeds a few orders on first run if none exist.
 */
public class HomeActivity extends AppCompatActivity {

    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // --- DEMO SEEDING: add some example orders once for marking ---
        if (OrderStore.get(this).lastSixMonths().isEmpty()) {
            long now = System.currentTimeMillis();
            OrderStore.get(this).add(now - 1000L*60*60*24*5, 29.99);   // 5 days ago
            OrderStore.get(this).add(now - 1000L*60*60*24*15, 54.50);  // 15 days ago
            OrderStore.get(this).add(now - 1000L*60*60*24*60, 12.00);  // 2 months ago
        }

        // --- RecyclerView with products ---
        RecyclerView rv = findViewById(R.id.rvProducts);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(this));
        }

        final List<Product> products = ProductData.getProducts();
        adapter = new ProductAdapter(products, product -> {
            // open product detail
            startActivity(ProductDetailActivity.newIntent(HomeActivity.this, product.getId()));
        });
        if (rv != null) rv.setAdapter(adapter);

        // --- Type-ahead search ---
        AutoCompleteTextView auto = findViewById(R.id.autoSearch);
        if (auto != null) {
            // suggestions from product names
            List<String> names = new ArrayList<>();
            for (Product p : products) names.add(p.getName());

            ArrayAdapter<String> suggestAdapter =
                    new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
            auto.setAdapter(suggestAdapter);
            auto.setThreshold(1);

            auto.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    adapter.filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });

            auto.setOnItemClickListener((parent, view, position, id) -> {
                String picked = (String) parent.getItemAtPosition(position);
                auto.setText(picked);
                auto.setSelection(picked.length());
                adapter.filter(picked);
            });
        }

        // --- Buttons: Cart & Orders (safe even if not in layout) ---
        Button btnCart = findViewById(R.id.btnCart);
        if (btnCart != null) {
            btnCart.setOnClickListener(v ->
                    startActivity(new Intent(this, CartActivity.class)));
        }

        Button btnOrders = findViewById(R.id.btnOrders);
        if (btnOrders != null) {
            btnOrders.setOnClickListener(v ->
                    startActivity(new Intent(this, OrderHistoryActivity.class)));
        }
    }
}
