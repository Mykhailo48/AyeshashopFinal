package com.example.ayeshashop;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.ayeshashop.models.Product;
import com.example.ayeshashop.utils.ProductData;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "product_id";
    public static Intent newIntent(Context c, String productId){
        Intent i = new Intent(c, ProductDetailActivity.class);
        i.putExtra(EXTRA_PRODUCT_ID, productId);
        return i;
    }

    private Product product;
    private int qty = 1;
    private static final int MAX_QTY = 99;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Toolbar as ActionBar + back arrow
        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar()!=null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Product Detail");
        }
        tb.setNavigationOnClickListener(v -> finish());

        String id = getIntent().getStringExtra(EXTRA_PRODUCT_ID);
        if (id == null) { Toast.makeText(this, "No product id", Toast.LENGTH_SHORT).show(); finish(); return; }

        for (Product p : ProductData.getProducts()) {
            if (id.equals(p.getId())) { product = p; break; }
        }
        if (product == null) { Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show(); finish(); return; }
        if (getSupportActionBar()!=null) getSupportActionBar().setTitle(product.getName());

        TextView tvName  = findViewById(R.id.tvName);
        TextView tvPrice = findViewById(R.id.tvPrice);
        TextView tvDesc  = findViewById(R.id.tvDesc);
        TextView tvQty   = findViewById(R.id.tvQty);
        Button btnMinus  = findViewById(R.id.btnMinus);
        Button btnPlus   = findViewById(R.id.btnPlus);
        Button btnAdd    = findViewById(R.id.btnAdd);

        tvName.setText(product.getName());
        tvPrice.setText(String.format(Locale.getDefault(), "$%.2f", product.getPrice()));
        tvDesc.setText(product.getDescription());
        tvQty.setText(String.valueOf(qty));

        btnMinus.setOnClickListener(v -> { if (qty > 1) { qty--; tvQty.setText(String.valueOf(qty)); } else Toast.makeText(this,"Min 1",Toast.LENGTH_SHORT).show(); });
        btnPlus.setOnClickListener(v -> { if (qty < MAX_QTY) { qty++; tvQty.setText(String.valueOf(qty)); } else Toast.makeText(this,"Max "+MAX_QTY,Toast.LENGTH_SHORT).show(); });
        btnAdd.setOnClickListener(v -> { CartStore.get(this).add(product.getId(), qty); Toast.makeText(this,"Added to cart",Toast.LENGTH_SHORT).show(); finish(); });
    }
}
