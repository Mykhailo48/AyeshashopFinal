package com.example.ayeshashop.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ayeshashop.R;
import com.example.ayeshashop.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    public interface OnProductClick {
        void onView(Product product);
    }

    private final List<Product> original;
    private final List<Product> visible;
    private final OnProductClick listener;

    public ProductAdapter(List<Product> data, OnProductClick listener) {
        this.original = new ArrayList<>(data);
        this.visible = new ArrayList<>(data);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Product p = visible.get(pos);
        h.iv.setImageResource(p.getImageResId());
        h.name.setText(p.getName());
        h.price.setText(String.format(Locale.getDefault(), "$%.2f", p.getPrice()));

        // Click on cart icon
        h.btn.setOnClickListener(v -> {
            if (listener != null) listener.onView(p);
        });
    }

    @Override
    public int getItemCount() {
        return visible.size();
    }

    public void filter(String query) {
        visible.clear();
        if (query == null || query.trim().isEmpty()) {
            visible.addAll(original);
        } else {
            String q = query.toLowerCase(Locale.ROOT);
            for (Product p : original) {
                if (p.getName().toLowerCase(Locale.ROOT).contains(q)) {
                    visible.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class VH extends RecyclerView.ViewHolder {
        ImageView iv;       // product image
        TextView name;      // product name
        TextView price;     // product price
        ImageView btn;      // cart icon (changed from Button to ImageView)

        public VH(@NonNull View itemView) {
            super(itemView);
            iv = itemView.findViewById(R.id.ivProduct);
            name = itemView.findViewById(R.id.tvProductName);
            price = itemView.findViewById(R.id.tvPrice);
            btn = itemView.findViewById(R.id.icCart);


        }
    }
}


