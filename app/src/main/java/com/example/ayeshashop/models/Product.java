package com.example.ayeshashop.models;

public class Product {
    private final String id;
    private final String name;
    private final double price;
    private final int imageResId; // drawable resource id
    private final String description;

    public Product(String id, String name, double price, int imageResId, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageResId = imageResId;
        this.description = description;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getImageResId() { return imageResId; }
    public String getDescription() { return description; }
}
