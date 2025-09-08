package com.example.ayeshashop.utils;

import com.example.ayeshashop.R;
import com.example.ayeshashop.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductData {

    public static List<Product> getProducts() {
        // Using launcher icon as placeholder. Replace with your own drawables later.
        int img = R.drawable.ic_launcher_foreground;

        List<Product> list = new ArrayList<>();
        list.add(new Product("P001", "Ayesha Lip Tint", 6.99, img, "Long-lasting lip tint"));
        list.add(new Product("P002", "Velvet Matte Lipstick", 7.49, img, "Rich color, smooth finish"));
        list.add(new Product("P003", "Hydra Glow Serum", 12.99, img, "Hydrating face serum"));
        list.add(new Product("P004", "Rose Blush", 5.99, img, "Natural rosy cheeks"));
        list.add(new Product("P005", "Lash Lift Mascara", 8.99, img, "Length + volume"));
        list.add(new Product("P006", "BB Cream SPF 30", 10.49, img, "Light coverage + SPF"));
        list.add(new Product("P007", "Nude Eyeshadow Palette", 9.99, img, "Everyday shades"));
        list.add(new Product("P008", "Aloe Face Mist", 4.99, img, "Refresh & hydrate"));
        list.add(new Product("P009", "Makeup Remover Balm", 6.49, img, "Melts away makeup"));
        list.add(new Product("P010", "Vitamin C Bright Cream", 11.99, img, "Glow boosting moisturizer"));
        return list;
    }

    public static List<String> getProductNames() {
        List<String> names = new ArrayList<>();
        for (Product p : getProducts()) names.add(p.getName());
        return names;
    }
}

