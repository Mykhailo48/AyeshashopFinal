package com.example.ayeshashop;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.ayeshashop.models.Product;
import com.example.ayeshashop.utils.ProductData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private EditText etName, etAddress, etPhone, etEmail;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_checkout);

        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Checkout");
        }
        tb.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.etFullName);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);

        Button btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> finish());

    }

    private void placeOrder() {
        String name  = etName.getText().toString().trim();
        String addr  = etAddress.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(addr)
                || TextUtils.isEmpty(phone) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Integer> cart = new HashMap<>(CartStore.get(this).all());
        if (cart.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build items & total snapshot
        double total = 0.0;
        Map<String, Product> pm = new HashMap<>();
        for (Product p : ProductData.getProducts()) pm.put(p.getId(), p);

        ArrayList<OrderStore.OrderItem> items = new ArrayList<>();
        for (Map.Entry<String, Integer> e : cart.entrySet()) {
            Product p = pm.get(e.getKey());
            if (p == null) continue;
            items.add(new OrderStore.OrderItem(p.getId(), p.getName(), e.getValue(), p.getPrice()));
            total += p.getPrice() * e.getValue();
        }

        long now = System.currentTimeMillis();
        String orderId = "ORD-" + now;

        // ✅ Save full order locally (for history/details)
        OrderStore.get(this).addFull(now, orderId, name, addr, phone, email, total, items);

        // Clear cart & show success
        CartStore.get(this).clear();
        new AlertDialog.Builder(this)
                .setTitle("Order placed")
                .setMessage("Your order has been placed successfully.\n\nOrder ID: " + orderId)
                .setCancelable(false)
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }
}
