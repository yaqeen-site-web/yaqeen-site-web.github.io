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

    /** One size/variant of a product. price 0 means "use the product price". */
    public static final class Size {
        public final String ar, en;
        public final int price;
        public Size(String ar, String en, int price) { this.ar = ar; this.en = en; this.price = price; }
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
        public int price = 0;          // 0 = not set yet, the site shows "price coming soon"
        public int old = 0;            // price before a discount, 0 = none
        public final List<Size> sizes = new ArrayList<>();
        // A key that is absent from a refreshed document is different from a key set to 0:
        // absent keeps the bundled value, 0 means the shop cleared it on purpose.
        public boolean hasPrice, hasOld, hasSizes;
        public String name(boolean arabic) { return arabic ? ar : en; }
        /** Price for a chosen size, falling back to the product price. */
        public int priceFor(int sizeIdx) {
            if (sizeIdx >= 0 && sizeIdx < sizes.size()) {
                int sp = sizes.get(sizeIdx).price;
                if (sp > 0) return sp;
            }
            return price;
        }
        public int oldFor(int sizeIdx) {
            if (sizeIdx >= 0 && sizeIdx < sizes.size()) {
                int sp = sizes.get(sizeIdx).price;
                if (sp > 0) return sp > 0 && old > sp ? old : 0;
            }
            return old > price ? old : 0;
        }
        public String sizeName(int sizeIdx, boolean arabic) {
            return sizeIdx >= 0 && sizeIdx < sizes.size() ? sizes.get(sizeIdx).name(arabic) : "";
        }
        public String desc(boolean arabic) { return arabic ? descAr : descEn; }
        public String unit(boolean arabic) { return unitFor(1, arabic); }

        /**
         * The unit written the way the number needs it: "20 قطعة", "10 قطع", "1 قطعة".
         * The catalogue stores both forms as "قطعة|قطع", so the raw value is never shown.
         */
        public String unitFor(int n, boolean arabic) {
            String raw = arabic ? unitAr : unitEn;
            String[] parts = raw.split("\\|");
            String one = parts[0].trim();
            String many = parts.length > 1 ? parts[1].trim() : one;
            if (!arabic) return n == 1 ? one : many;
            if (n >= 3 && n <= 10) return many;
            return one;
        }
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
                pr.hasPrice = p.containsKey("price");
                pr.price = Math.max(0, Json.num(p, "price", 0));
                pr.hasOld = p.containsKey("old");
                pr.old = Math.max(0, Json.num(p, "old", 0));
                pr.hasSizes = p.containsKey("sizes");
                List<Object> sz = Json.list(p.get("sizes"));
                if (sz != null) {
                    for (Object so : sz) {
                        Map<String, Object> sm = Json.obj(so);
                        if (sm == null) continue;
                        String sa = Json.str(sm, "ar", ""), se = Json.str(sm, "en", "");
                        if (sa.isEmpty() && se.isEmpty()) continue;
                        if (sa.isEmpty()) sa = se;
                        if (se.isEmpty()) se = sa;
                        pr.sizes.add(new Size(sa, se, Math.max(0, Json.num(sm, "price", 0))));
                    }
                }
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
                if (lp != null) {
                    if (!rp.hasPrice) rp.price = lp.price;
                    if (!rp.hasOld) rp.old = lp.old;
                    if (!rp.hasSizes) rp.sizes.addAll(lp.sizes);
                }
                if (rp.img.isEmpty() && lp != null) rp.img = lp.img;
                if (rp.img.isEmpty()) rp.img = "img/p" + rp.id + ".jpg";
            }
        }
        return remote;
    }
}
