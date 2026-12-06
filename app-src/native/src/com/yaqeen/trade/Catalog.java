package com.yaqeen.trade;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Holds the catalogue in memory: the bundled copy, replaced by a newer refresh when one arrives. */
public final class Catalog {

    private static Model model;

    private Catalog() {}

    public static synchronized Model get(Context c) {
        if (model == null) model = load(c.getApplicationContext());
        return model;
    }

    public static synchronized Model get() {
        return model;
    }

    public static synchronized void set(Model m) {
        if (m != null) model = m;
    }

    private static Model load(Context c) {
        SharedPreferences prefs = c.getSharedPreferences("yaqeen", Context.MODE_PRIVATE);
        String stored = prefs.getString("catalogJson", "");
        if (stored != null && !stored.isEmpty()) {
            Model m = Model.parse(stored);
            if (m != null) return m;
        }
        Model bundled = Model.parse(readAsset(c, "catalog.json"));
        return bundled != null ? bundled : new Model();
    }

    static String readAsset(Context c, String path) {
        try {
            InputStream in = c.getAssets().open(path);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            return new String(bo.toByteArray(), "UTF-8");
        } catch (Throwable t) {
            return null;
        }
    }
}
