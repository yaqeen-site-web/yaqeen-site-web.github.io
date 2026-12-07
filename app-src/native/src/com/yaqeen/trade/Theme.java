package com.yaqeen.trade;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * The hero's look and its copy, served from the site as data.
 *
 * The published theme.json is the single source for the hero's colours, gradients, the gold
 * glow, the wordmark's metal, the Arabic lines and the hero copy. The app fetches it once per
 * launch, caches it, and falls back to the defaults below on any failure, silently, exactly like
 * the catalogue refresh. A look change after this build is a data change on the site, not a
 * release. The site reads the same file, so the two cannot drift.
 *
 * Everything here is colour + numbers + text. No HTML, no WebView: the hero is still drawn
 * natively from these values.
 */
public final class Theme {

    public static final String URL = "https://yaqeen-site-web.github.io/app/theme.json";

    // ---- the bundled look: deep navy, one tight gold light, heavy metal on the wordmark ----
    public int bgFrom = 0xFF0B1B31;
    public int bgTo = 0xFF02040A;
    public float bgAngle = 100f;
    public int vignette = 0x99010408;
    public int lattice = 0x12D9B45F;

    public int glowCore = 0x66FFE9AE;
    public int glowMid = 0x33E8C170;
    public int glowEdge = 0x14C79B3E;
    public float glowRadius = 0.42f;
    public float glowCx = 0.5f;
    public float glowCy = 0.20f;
    public float glowBreath = 0.05f;

    public int[] metal = {
            0xFFFFFDF2, 0xFFFFF0C4, 0xFFE9C879, 0xFFB98A2E, 0xFF5E3F0D, 0xFF8A6520, 0xFFF7E6B4
    };
    public float[] metalAt = {0f, 0.12f, 0.30f, 0.52f, 0.68f, 0.84f, 1f};
    public int edgeColor = 0xC0FFFFFF;
    public int haloColor = 0x8CF3D98B;
    public float haloRadiusDp = 22f;
    public int sweepColor = 0x8CFFFDF5;

    public int tagTop = 0xFFFFF3D2;
    public int tagBottom = 0xFFC79B3E;
    public int tag2Color = 0xFFDDBE78;

    public String ctaText = "";
    public String noteText = "";
    public String tagline = "";
    public String tagline2 = "";

    private int stamp;

    private Theme() {}

    /** Stable id of the current values, so views can rebuild gradients only when they change. */
    public int stamp() { return stamp; }

    private void restamp() {
        int h = 17;
        h = h * 31 + bgFrom; h = h * 31 + bgTo; h = h * 31 + (int) bgAngle;
        h = h * 31 + vignette; h = h * 31 + lattice;
        h = h * 31 + glowCore; h = h * 31 + glowMid; h = h * 31 + glowEdge;
        h = h * 31 + (int) (glowRadius * 1000); h = h * 31 + (int) (glowCx * 1000);
        h = h * 31 + (int) (glowCy * 1000);
        for (int c : metal) h = h * 31 + c;
        h = h * 31 + edgeColor; h = h * 31 + haloColor; h = h * 31 + sweepColor;
        h = h * 31 + tagTop; h = h * 31 + tagBottom; h = h * 31 + tag2Color;
        stamp = h;
    }

    private static Theme current;

    /** The theme in force: the cached published one, or the bundled defaults. */
    public static synchronized Theme get(Context c) {
        if (current == null) {
            Theme t = null;
            try {
                SharedPreferences p = c.getApplicationContext()
                        .getSharedPreferences("yaqeen", Context.MODE_PRIVATE);
                String json = p.getString("themeJson", "");
                if (json != null && !json.isEmpty()) t = parse(json);
            } catch (Throwable ignored) {
                t = null;
            }
            if (t == null) t = new Theme();
            t.restamp();
            current = t;
        }
        return current;
    }

    /** Replaces the theme in force. Returns true when the values actually changed. */
    public static synchronized boolean set(Theme next) {
        if (next == null) return false;
        next.restamp();
        int before = current == null ? 0 : current.stamp;
        current = next;
        return before != next.stamp;
    }

    /**
     * Fetches the published theme. Never throws and never shows anything: a failure leaves the
     * current values in place. {@code onNew} runs on the caller's thread when values changed.
     */
    public static void refresh(Context c, Runnable onNew) {
        Context app = c.getApplicationContext();
        SharedPreferences p = app.getSharedPreferences("yaqeen", Context.MODE_PRIVATE);
        long last = p.getLong("themeCheck", 0L);
        if (System.currentTimeMillis() - last < 10 * 60 * 1000L) return;
        p.edit().putLong("themeCheck", System.currentTimeMillis()).apply();
        String body = Remote.fetch(URL, 3000, 3000);
        if (body == null) return;
        Theme next = parse(body);
        if (next == null) return;
        if (set(next)) {
            p.edit().putString("themeJson", body).apply();
            if (onNew != null) onNew.run();
        } else {
            p.edit().putString("themeJson", body).apply();
        }
    }

    /** Parses the published document. Any missing or broken field keeps its default. */
    public static Theme parse(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            JSONObject o = new JSONObject(json);
            Theme t = new Theme();

            JSONObject bg = o.optJSONObject("bg");
            if (bg != null) {
                t.bgFrom = color(bg.optString("from", ""), t.bgFrom);
                t.bgTo = color(bg.optString("to", ""), t.bgTo);
                t.bgAngle = (float) bg.optDouble("angle", t.bgAngle);
            }
            t.vignette = color(o.optString("vignette", ""), t.vignette);
            t.lattice = color(o.optString("lattice", ""), t.lattice);

            JSONObject glow = o.optJSONObject("glow");
            if (glow != null) {
                t.glowCore = color(glow.optString("core", ""), t.glowCore);
                t.glowMid = color(glow.optString("mid", ""), t.glowMid);
                t.glowEdge = color(glow.optString("edge", ""), t.glowEdge);
                t.glowRadius = (float) glow.optDouble("radius", t.glowRadius);
                t.glowCx = (float) glow.optDouble("cx", t.glowCx);
                t.glowCy = (float) glow.optDouble("cy", t.glowCy);
                t.glowBreath = (float) glow.optDouble("breath", t.glowBreath);
            }

            JSONObject mark = o.optJSONObject("wordmark");
            if (mark != null) {
                JSONArray stops = mark.optJSONArray("stops");
                if (stops != null && stops.length() >= 2) {
                    int n = stops.length();
                    int[] cs = new int[n];
                    float[] at = new float[n];
                    boolean ok = true;
                    for (int i = 0; i < n; i++) {
                        JSONObject s = stops.optJSONObject(i);
                        if (s == null) { ok = false; break; }
                        cs[i] = color(s.optString("c", ""), 0);
                        if (cs[i] == 0) { ok = false; break; }
                        at[i] = (float) s.optDouble("p", i / (float) (n - 1));
                    }
                    if (ok) { t.metal = cs; t.metalAt = at; }
                }
                t.edgeColor = color(mark.optString("edge", ""), t.edgeColor);
                t.haloColor = color(mark.optString("halo", ""), t.haloColor);
                t.haloRadiusDp = (float) mark.optDouble("haloRadius", t.haloRadiusDp);
                t.sweepColor = color(mark.optString("sweep", ""), t.sweepColor);
            }

            JSONObject tag = o.optJSONObject("tagline");
            if (tag != null) {
                t.tagTop = color(tag.optString("top", ""), t.tagTop);
                t.tagBottom = color(tag.optString("bottom", ""), t.tagBottom);
            }
            JSONObject tag2 = o.optJSONObject("tagline2");
            if (tag2 != null) t.tag2Color = color(tag2.optString("color", ""), t.tag2Color);

            JSONObject copy = o.optJSONObject("copy");
            if (copy != null) {
                t.ctaText = copy.optString("cta", "");
                t.noteText = copy.optString("note", "");
                t.tagline = copy.optString("tagline", "");
                t.tagline2 = copy.optString("tagline2", "");
            }
            return t;
        } catch (Throwable bad) {
            return null;
        }
    }

    /** "#RRGGBB", "#AARRGGBB" or "AARRGGBB"; anything else keeps {@code fallback}. */
    private static int color(String v, int fallback) {
        if (v == null) return fallback;
        String s = v.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 6) s = "FF" + s;
        if (s.length() != 8) return fallback;
        try {
            long x = Long.parseLong(s, 16);
            return (int) (x & 0xFFFFFFFFL);
        } catch (Throwable t) {
            return fallback;
        }
    }
}
