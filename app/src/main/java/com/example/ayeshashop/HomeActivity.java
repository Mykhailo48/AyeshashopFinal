package com.example.ayeshashop;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ayeshashop.adapters.ProductAdapter;
import com.example.ayeshashop.models.Product;
import com.example.ayeshashop.utils.ProductData;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // RecyclerView
        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<Product> products = ProductData.getProducts();
        adapter = new ProductAdapter(products, product -> {
            // for now, show a toast; later navigate to detail screen
            Toast.makeText(HomeActivity.this,
                    product.getName() + " - $" + product.getPrice(),
                    Toast.LENGTH_SHORT).show();
        });
        rv.setAdapter(adapter);

        // Type-ahead search using local names
        AutoCompleteTextView auto = findViewById(R.id.autoSearch);
        ArrayAdapter<String> nameAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                ProductData.getProductNames()
        );
        auto.setAdapter(nameAdapter);
        auto.setThreshold(1);

        auto.addTextChangedListener(new SimpleTextWatcher() {
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
        });

        auto.setOnItemClickListener((parent, view, position, id) -> {
            String picked = (String) parent.getItemAtPosition(position);
            auto.setText(picked);
            adapter.filter(picked);
        });
    }
}

