package com.example.ayeshashop;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class CartStore {
    private static final String PREF = "cart_store";
    private static final String KEY = "items"; // JSON { productId: qty }
    private final SharedPreferences sp;

    private CartStore(Context c){ sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE); }
    public static CartStore get(Context c){ return new CartStore(c.getApplicationContext()); }

    private Map<String,Integer> read(){
        Map<String,Integer> map = new HashMap<>();
        try {
            JSONObject o = new JSONObject(sp.getString(KEY, "{}"));
            Iterator<String> it = o.keys();
            while(it.hasNext()){
                String id = it.next(); map.put(id, o.getInt(id));
            }
        } catch(Exception ignored){}
        return map;
    }
    private void write(Map<String,Integer> map){
        JSONObject o = new JSONObject(map);
        sp.edit().putString(KEY, o.toString()).apply();
    }

    public void add(String productId, int qty){
        Map<String,Integer> m = read();
        int cur = m.getOrDefault(productId,0);
        m.put(productId, cur + qty);
        write(m);
    }
    public void setQty(String productId, int qty){
        Map<String,Integer> m = read();
        if(qty<=0) m.remove(productId); else m.put(productId, qty);
        write(m);
    }
    public Map<String,Integer> all(){ return read(); }
    public void clear(){ sp.edit().remove(KEY).apply(); }
}
