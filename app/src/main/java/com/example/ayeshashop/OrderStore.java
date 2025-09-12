package com.example.ayeshashop;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Local order storage using SharedPreferences (persists per device). */
public class OrderStore {
    private static final String PREF = "order_store";
    private static final String KEY  = "orders"; // JSON array of orders

    private final SharedPreferences sp;

    private OrderStore(Context c) {
        sp = c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }
    public static OrderStore get(Context c) { return new OrderStore(c); }

    /** Add a minimal order (legacy). */
    public void add(long dateMs, double total) {
        addFull(dateMs, "ORD-" + dateMs, null, null, null, null, total, new ArrayList<>());
    }

    /** Add a full order with customer + items snapshot. */
    public void addFull(long dateMs, String id,
                        String name, String address, String phone, String email,
                        double total, List<OrderItem> items) {
        try {
            JSONArray arr = new JSONArray(sp.getString(KEY, "[]"));
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("dateMs", dateMs);
            o.put("total", total);
            if (name != null) o.put("name", name);
            if (address != null) o.put("address", address);
            if (phone != null) o.put("phone", phone);
            if (email != null) o.put("email", email);

            JSONArray jItems = new JSONArray();
            if (items != null) {
                for (OrderItem it : items) {
                    JSONObject ji = new JSONObject();
                    ji.put("productId", it.productId);
                    ji.put("name", it.name);
                    ji.put("qty", it.qty);
                    ji.put("price", it.price);
                    jItems.put(ji);
                }
            }
            o.put("items", jItems);

            arr.put(o);
            sp.edit().putString(KEY, arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    /** All orders (newest first). */
    public List<Order> listAll() { return filterByCutoff(0); }

    public List<Order> listWithinDays(int days) {
        long cutoff = System.currentTimeMillis() - 1000L*60*60*24*days;
        return filterByCutoff(cutoff);
    }
    public List<Order> listWithinMonths(int months) {
        long cutoff = System.currentTimeMillis() - 1000L*60*60*24*30L*months; // approx
        return filterByCutoff(cutoff);
    }
    public List<Order> lastSixMonths() { return listWithinMonths(6); }

    /** Fetch a single order by id (null if not found). */
    public Order getById(String id) {
        try {
            JSONArray arr = new JSONArray(sp.getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String oid = o.optString("id", String.valueOf(o.optLong("dateMs", 0)));
                if (id.equals(oid)) return parseOrder(o);
            }
        } catch (Exception ignored) {}
        return null;
    }

    // ===== helpers =====
    private List<Order> filterByCutoff(long cutoff) {
        List<Order> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                long ms = o.optLong("dateMs", 0);
                if (ms >= cutoff) list.add(parseOrder(o));
            }
        } catch (Exception ignored) {}
        Collections.sort(list, (a, b) -> Long.compare(b.dateMs, a.dateMs));
        return list;
    }

    private Order parseOrder(JSONObject o) {
        long ms = o.optLong("dateMs", 0);
        double total = o.optDouble("total", 0.0);
        String id = o.optString("id", String.valueOf(ms));
        Order ord = new Order(id, ms, total);
        ord.name = o.optString("name", "");
        ord.address = o.optString("address", "");
        ord.phone = o.optString("phone", "");
        ord.email = o.optString("email", "");

        JSONArray arr = o.optJSONArray("items");
        if (arr != null) {
            for (int j = 0; j < arr.length(); j++) {
                JSONObject ji = arr.optJSONObject(j);
                if (ji == null) continue;
                ord.items.add(new OrderItem(
                        ji.optString("productId",""),
                        ji.optString("name",""),
                        ji.optInt("qty",0),
                        ji.optDouble("price",0.0)
                ));
            }
        }
        return ord;
    }

    // ===== models =====
    public static class Order {
        public final String id;
        public final long dateMs;
        public final double total;
        public String name="", address="", phone="", email="";
        public final List<OrderItem> items = new ArrayList<>();
        public Order(String id, long ms, double total) { this.id=id; this.dateMs=ms; this.total=total; }
    }
    public static class OrderItem {
        public final String productId, name; public final int qty; public final double price;
        public OrderItem(String productId, String name, int qty, double price) {
            this.productId = productId; this.name = name; this.qty = qty; this.price = price;
        }
    }
}
