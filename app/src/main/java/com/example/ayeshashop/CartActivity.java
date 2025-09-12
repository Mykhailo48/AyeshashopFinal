package com.example.ayeshashop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ayeshashop.models.Product;
import com.example.ayeshashop.utils.ProductData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private static final int MAX_QTY = 99;
    private CartStore store;
    private final Map<String, Product> productMap = new HashMap<>();
    private RecyclerView rv;
    private CartAdapter adapter;
    private TextView tvTotal;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar()!=null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cart");
        }
        tb.setNavigationOnClickListener(v -> finish());

        for (Product p : ProductData.getProducts()) productMap.put(p.getId(), p);
        store = CartStore.get(this);

        rv = findViewById(R.id.rvCart);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter();
        rv.setAdapter(adapter);

        tvTotal = findViewById(R.id.tvTotal);

        Button btnCheckout = findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            if (store.all().isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, CheckoutActivity.class));
        });

        refresh();
    }

    private void refresh() {
        adapter.setItems(buildItemsFromStore());
        updateTotal();
    }

    private List<Item> buildItemsFromStore() {
        List<Item> items = new ArrayList<>();
        for (Map.Entry<String, Integer> e : store.all().entrySet()) {
            Product p = productMap.get(e.getKey());
            if (p == null) continue;
            items.add(new Item(e.getKey(), p, e.getValue()));
        }
        return items;
    }

    private void updateTotal() {
        double total = 0;
        for (Map.Entry<String, Integer> e : store.all().entrySet()) {
            Product p = productMap.get(e.getKey());
            if (p != null) total += p.getPrice() * e.getValue();
        }
        tvTotal.setText(String.format(Locale.getDefault(), "Total: $%.2f", total));
    }

    static class Item {
        final String id; final Product product; final int qty;
        Item(String id, Product product, int qty) { this.id=id; this.product=product; this.qty=qty; }
    }

    class CartAdapter extends RecyclerView.Adapter<VH> {
        private final List<Item> items = new ArrayList<>();
        void setItems(List<Item> newItems) { items.clear(); items.addAll(newItems); notifyDataSetChanged(); }

        @NonNull @Override public VH onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            android.view.View v = getLayoutInflater().inflate(R.layout.row_cart_item, parent, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int position) {
            Item it = items.get(position);
            h.name.setText(it.product.getName());
            h.priceEach.setText(String.format(Locale.getDefault(), "$%.2f", it.product.getPrice()));
            h.qty.setText(String.valueOf(it.qty));

            h.btnMinus.setOnClickListener(v -> { store.setQty(it.id, it.qty - 1); refresh(); });
            h.btnPlus.setOnClickListener(v -> {
                if (it.qty >= MAX_QTY) { Toast.makeText(CartActivity.this, "Max " + MAX_QTY, Toast.LENGTH_SHORT).show(); return; }
                store.setQty(it.id, it.qty + 1); refresh();
            });
        }

        @Override public int getItemCount() { return items.size(); }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name, priceEach, qty; final Button btnMinus, btnPlus;
        VH(@NonNull android.view.View v) {
            super(v);
            name = v.findViewById(R.id.tvName);
            priceEach = v.findViewById(R.id.tvPrice);
            qty = v.findViewById(R.id.tvQty);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnPlus  = v.findViewById(R.id.btnPlus);
        }
    }
}
