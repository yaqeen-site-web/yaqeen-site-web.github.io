package com.yaqeen.trade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The catalogue data plus the pure merge rules. No Android imports, so it can be tested on the JVM. */
public final class Model {

    public static final class Category {
        public final String id, ar, en;
        public Category(String id, String ar, String en) { this.id = id; this.ar = ar; this.en = en; }
        public String name(boolean arabic) { return arabic ? ar : en; }
    }

    public static final class Product {
        public int id;
        public String cat = "", ar = "", en = "", brand = "";
        public String unitAr = "قطعة", unitEn = "piece";
        public String descAr = "", descEn = "";
        public String img = "";        // bundled asset path, always present
        public String imgUrl = "";     // remote photo, empty when the bundled one is final
        public String imgv = "";       // remote photo version key
        public int min = 1;
        public String name(boolean arabic) { return arabic ? ar : en; }
        public String desc(boolean arabic) { return arabic ? descAr : descEn; }
        public String unit(boolean arabic) { return arabic ? unitAr : unitEn; }
    }

    public int version;
    public String updated = "";
    public String whatsapp = "201273474911";
    public final List<Category> categories = new ArrayList<>();
    public final List<Product> products = new ArrayList<>();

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

    public Product product(int id) {
        for (Product p : products) if (p.id == id) return p;
        return null;
    }

    public List<Product> search(String q) {
        List<Product> out = new ArrayList<>();
        if (q == null) return out;
        String s = q.trim().toLowerCase();
        if (s.isEmpty()) return out;
        for (Product p : products) {
            if (p.ar.toLowerCase().contains(s) || p.en.toLowerCase().contains(s)
                    || p.brand.toLowerCase().contains(s)) out.add(p);
        }
        return out;
    }

    /** Parses a catalogue document. Returns null when the document is unusable. */
    public static Model parse(String json) {
        Map<String, Object> root = Json.obj(Json.parse(json));
        if (root == null) return null;
        Model m = new Model();
        m.version = Json.num(root, "version", 0);
        m.updated = Json.str(root, "updated", "");
        m.whatsapp = Json.str(root, "whatsapp", "201273474911");
        List<Object> cats = Json.list(root.get("categories"));
        if (cats != null) {
            for (Object o : cats) {
                Map<String, Object> c = Json.obj(o);
                if (c == null) continue;
                String id = Json.str(c, "id", "");
                if (id.isEmpty()) continue;
                m.categories.add(new Category(id, Json.str(c, "ar", ""), Json.str(c, "en", "")));
            }
        }
        List<Object> ps = Json.list(root.get("products"));
        if (ps != null) {
            for (Object o : ps) {
                Map<String, Object> p = Json.obj(o);
                if (p == null) continue;
                Product pr = new Product();
                pr.id = Json.num(p, "id", 0);
                if (pr.id <= 0) continue;
                pr.cat = Json.str(p, "cat", "");
                pr.ar = Json.str(p, "ar", "");
                pr.en = Json.str(p, "en", "");
                pr.brand = Json.str(p, "brand", "");
                pr.unitAr = Json.str(p, "unitAr", "قطعة");
                pr.unitEn = Json.str(p, "unitEn", "piece");
                pr.descAr = Json.str(p, "descAr", pr.ar);
                pr.descEn = Json.str(p, "descEn", pr.en);
                pr.img = Json.str(p, "img", "");
                pr.imgUrl = Json.str(p, "imgUrl", "");
                pr.imgv = Json.str(p, "imgv", "");
                pr.min = Math.max(1, Json.num(p, "min", 1));
                m.products.add(pr);
            }
        }
        if (m.products.isEmpty() || m.categories.isEmpty()) return null;
        return m;
    }

    /**
     * Returns the remote catalogue when it is newer and complete, otherwise null.
     * A newer document never loses a bundled photo: any product it describes without an
     * image keeps the bundled one, so a partial remote document cannot blank the grid.
     */
    public static Model mergeIfNewer(Model current, String remoteJson) {
        Model remote = parse(remoteJson);
        if (remote == null) return null;
        if (current != null && remote.version <= current.version) return null;
        if (current != null) {
            for (Product rp : remote.products) {
                Product lp = current.product(rp.id);
                if (rp.img.isEmpty() && lp != null) rp.img = lp.img;
                if (rp.img.isEmpty()) rp.img = "img/p" + rp.id + ".jpg";
            }
        }
        return remote;
    }
}
