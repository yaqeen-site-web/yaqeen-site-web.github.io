package com.yaqeen.trade;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** App state that outlives a screen: language, cart and the current search text. */
public final class Store {
    private static Store instance;

    public interface Listener { void onStoreChanged(); }

    private final SharedPreferences prefs;
    private final LinkedHashMap<Integer, Integer> cart = new LinkedHashMap<>();
    private final LinkedHashMap<Integer, Integer> sizes = new LinkedHashMap<>();
    private boolean arabic = true;
    private final List<Listener> listeners = new ArrayList<>();

    private Store(Context c) {
        prefs = c.getApplicationContext().getSharedPreferences("yaqeen", Context.MODE_PRIVATE);
        arabic = prefs.getBoolean("arabic", true);
        try {
            String raw = prefs.getString("cart", "");
            if (raw != null && !raw.isEmpty()) {
                JSONObject o = new JSONObject(raw);
                for (java.util.Iterator<String> it = o.keys(); it.hasNext(); ) {
                    String k = it.next();
                    cart.put(Integer.parseInt(k), o.optInt(k, 1));
                }
            }
            String rawSizes = prefs.getString("cartSizes", "");
            if (rawSizes != null && !rawSizes.isEmpty()) {
                JSONObject o = new JSONObject(rawSizes);
                for (java.util.Iterator<String> it = o.keys(); it.hasNext(); ) {
                    String k = it.next();
                    sizes.put(Integer.parseInt(k), o.optInt(k, 0));
                }
            }
        } catch (Exception ignored) { }
    }

    public static synchronized Store get(Context c) {
        if (instance == null) instance = new Store(c);
        return instance;
    }

    public static synchronized Store get() { return instance; }

    public boolean isArabic() { return arabic; }

    public void setArabic(boolean v) {
        if (arabic == v) return;
        arabic = v;
        prefs.edit().putBoolean("arabic", v).apply();
        notifyAll_();
    }

    public void addListener(Listener l) { if (!listeners.contains(l)) listeners.add(l); }
    public void removeListener(Listener l) { listeners.remove(l); }

    private void notifyAll_() {
        for (Listener l : new ArrayList<>(listeners)) l.onStoreChanged();
    }

    // ---- cart ----
    public void add(int productId, int qty) {
        Integer cur = cart.get(productId);
        cart.put(productId, (cur == null ? 0 : cur) + Math.max(1, qty));
        saveCart();
        notifyAll_();
    }

    public void setQty(int productId, int qty) {
        if (qty <= 0) cart.remove(productId); else cart.put(productId, qty);
        saveCart();
        notifyAll_();
    }

    public void remove(int productId) {
        cart.remove(productId);
        sizes.remove(productId);
        saveSizes();
        saveCart();
        notifyAll_();
    }

    public void clearCart() { cart.clear(); saveCart(); notifyAll_(); }

    /** The size/variant chosen for a product, -1 when the product has none. */
    public int sizeOf(int productId) {
        Integer v = sizes.get(productId);
        return v == null ? -1 : v;
    }

    public void setSize(int productId, int idx) {
        sizes.put(productId, idx);
        saveSizes();
    }

    private void saveSizes() {
        try {
            JSONObject o = new JSONObject();
            for (Map.Entry<Integer, Integer> e : sizes.entrySet()) o.put(String.valueOf(e.getKey()), e.getValue());
            prefs.edit().putString("cartSizes", o.toString()).apply();
        } catch (Exception ignored) { }
    }

    public int qtyOf(int productId) {
        Integer v = cart.get(productId);
        return v == null ? 0 : v;
    }

    public int cartCount() {
        int n = 0;
        for (Integer v : cart.values()) n += v;
        return n;
    }

    public int cartLines() { return cart.size(); }

    public Map<Integer, Integer> cartItems() { return cart; }

    private void saveCart() {
        try {
            JSONObject o = new JSONObject();
            for (Map.Entry<Integer, Integer> e : cart.entrySet()) o.put(String.valueOf(e.getKey()), e.getValue());
            prefs.edit().putString("cart", o.toString()).apply();
        } catch (Exception ignored) { }
    }
}
