package com.yaqeen.trade;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Product catalogue, loaded once from assets/catalog.json. */
public final class Catalog {

    public static final class Category {
        public final String id, ar, en;
        Category(String id, String ar, String en) { this.id = id; this.ar = ar; this.en = en; }
        public String name(boolean arabic) { return arabic ? ar : en; }
    }

    public static final class Product {
        public int id;
        public String cat, ar, en, brand, unitAr, unitEn, descAr, descEn, img;
        public int min;
        public String name(boolean arabic) { return arabic ? ar : en; }
        public String desc(boolean arabic) { return arabic ? descAr : descEn; }
        public String unit(boolean arabic) { return arabic ? unitAr : unitEn; }
    }

    private static Catalog instance;
    public final List<Category> categories = new ArrayList<>();
    public final List<Product> products = new ArrayList<>();
    public String whatsapp = "201273474911";

    public static synchronized Catalog get(Context c) {
        if (instance == null) instance = load(c.getApplicationContext());
        return instance;
    }

    private static Catalog load(Context c) {
        Catalog cat = new Catalog();
        try {
            InputStream in = c.getAssets().open("catalog.json");
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            JSONObject root = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
            if (root.has("whatsapp")) cat.whatsapp = root.getString("whatsapp");
            JSONArray cs = root.getJSONArray("categories");
            for (int i = 0; i < cs.length(); i++) {
                JSONObject o = cs.getJSONObject(i);
                cat.categories.add(new Category(o.getString("id"), o.getString("ar"), o.getString("en")));
            }
            JSONArray ps = root.getJSONArray("products");
            for (int i = 0; i < ps.length(); i++) {
                JSONObject o = ps.getJSONObject(i);
                Product p = new Product();
                p.id = o.getInt("id");
                p.cat = o.getString("cat");
                p.ar = o.getString("ar");
                p.en = o.getString("en");
                p.brand = o.optString("brand", "");
                p.unitAr = o.optString("unitAr", "قطعة");
                p.unitEn = o.optString("unitEn", "piece");
                p.descAr = o.optString("descAr", p.ar);
                p.descEn = o.optString("descEn", p.en);
                p.img = o.optString("img", "");
                p.min = Math.max(1, o.optInt("min", 1));
                cat.products.add(p);
            }
        } catch (Exception e) {
            // A catalogue that will not parse must not crash the app; the UI shows an empty state.
            android.util.Log.e("Yaqeen", "catalog load failed", e);
        }
        return cat;
    }

    public Category category(String id) {
        for (Category c : categories) if (c.id.equals(id)) return c;
        return null;
    }

    public List<Product> byCategory(String id) {
        List<Product> out = new ArrayList<>();
        for (Product p : products) if (p.cat.equals(id)) out.add(p);
        return out;
    }

    public int countIn(String id) { return byCategory(id).size(); }

    public List<Product> search(String q) {
        List<Product> out = new ArrayList<>();
        if (q == null) return out;
        String s = q.trim().toLowerCase();
        if (s.isEmpty()) return out;
        for (Product p : products) {
            if (p.ar.toLowerCase().contains(s) || p.en.toLowerCase().contains(s)
                    || p.brand.toLowerCase().contains(s) || p.descAr.contains(q.trim())
                    || p.descEn.toLowerCase().contains(s)) out.add(p);
        }
        return out;
    }

    public Product product(int id) {
        for (Product p : products) if (p.id == id) return p;
        return null;
    }
}
