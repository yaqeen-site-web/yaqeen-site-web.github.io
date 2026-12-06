package com.yaqeen.trade;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** The one network call in the app: fetching the published catalogue. Returns null on any failure. */
public final class Remote {

    /** Where Ali's site publishes the generated catalogue. */
    public static final String CATALOG_URL = "https://yaqeen-site-web.github.io/app/catalog.json";

    private static final int CONNECT_MS = 3000;
    private static final int READ_MS = 3000;

    private Remote() {}

    public static String fetch(String url) {
        return fetch(url, CONNECT_MS, READ_MS);
    }

    public static String fetch(String url, int connectMs, int readMs) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(connectMs);
            c.setReadTimeout(readMs);
            c.setUseCaches(false);
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("User-Agent", "Yaqeen-Android");
            if (c.getResponseCode() != 200) return null;
            InputStream in = c.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            return new String(bo.toByteArray(), "UTF-8");
        } catch (Throwable t) {
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
