package com.yaqeen.trade;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Product photos: bundled asset first, refreshed file from the cache when one exists.
 * A download that fails leaves the bundled photo on screen; nothing ever goes blank.
 */
public final class Img {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Integer> DOWNLOADING = new HashSet<>();
    private static LruCache<String, Bitmap> cache;
    private static AssetManager assets;
    private static File cacheDir;

    private Img() {}

    private static synchronized LruCache<String, Bitmap> cache() {
        if (cache == null) {
            int maxKb = (int) (Runtime.getRuntime().maxMemory() / 1024);
            cache = new LruCache<String, Bitmap>(maxKb / 6) {
                @Override protected int sizeOf(String key, Bitmap b) { return b.getByteCount() / 1024; }
            };
        }
        return cache;
    }

    public static void init(AssetManager am, File dir) {
        assets = am;
        cacheDir = dir;
    }

    private static File remoteFile(Model.Product p) {
        if (cacheDir == null || p.imgUrl.isEmpty()) return null;
        String tag = p.imgv.isEmpty() ? Integer.toHexString(p.imgUrl.hashCode()) : p.imgv;
        return new File(cacheDir, "img_" + p.id + "_" + tag + ".jpg");
    }

    public static void load(final ImageView view, final Model.Product p, final int w, final int h,
                            final int placeholder) {
        if (p == null) { view.setImageResource(placeholder); return; }
        final File f = remoteFile(p);
        if (f != null && f.exists() && f.length() > 1000) {
            loadFile(view, f, p, w, h, placeholder);
            return;
        }
        loadAsset(view, p.img, w, h, placeholder);
        if (f != null) download(p, f, view, w, h);
    }

    private static String keyOf(Model.Product p, int w, int h) {
        return p.id + "@" + w + "x" + h + "#" + (p.imgUrl.isEmpty() ? "b" : p.imgv);
    }

    private static void loadAsset(final ImageView view, final String path, final int w, final int h,
                                  final int placeholder) {
        if (path == null || path.isEmpty()) { view.setImageResource(placeholder); return; }
        final String key = "a:" + path + "@" + w + "x" + h;
        Bitmap hit = cache().get(key);
        if (hit != null) { view.setTag(key); view.setImageBitmap(hit); return; }
        view.setImageResource(placeholder);
        view.setTag(key);
        POOL.execute(new Runnable() {
            @Override public void run() {
                final Bitmap b = decodeAsset(path, w, h);
                if (b == null) return;
                cache().put(key, b);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (key.equals(view.getTag())) {
                            view.setImageBitmap(b);
                            view.setAlpha(0f);
                            view.animate().alpha(1f).setDuration(150).start();
                        }
                    }
                });
            }
        });
    }

    private static void loadFile(final ImageView view, final File f, final Model.Product p,
                                 final int w, final int h, final int placeholder) {
        final String key = keyOf(p, w, h);
        Bitmap hit = cache().get(key);
        if (hit != null) { view.setTag(key); view.setImageBitmap(hit); return; }
        view.setImageResource(placeholder);
        view.setTag(key);
        POOL.execute(new Runnable() {
            @Override public void run() {
                final Bitmap b = decodeFile(f, w, h);
                if (b == null) { loadAssetOnMain(view, p, w, h, placeholder); return; }
                cache().put(key, b);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (key.equals(view.getTag())) {
                            view.setImageBitmap(b);
                            view.setAlpha(0f);
                            view.animate().alpha(1f).setDuration(150).start();
                        }
                    }
                });
            }
        });
    }

    private static void loadAssetOnMain(final ImageView view, final Model.Product p, final int w,
                                        final int h, final int placeholder) {
        MAIN.post(new Runnable() {
            @Override public void run() { loadAsset(view, p.img, w, h, placeholder); }
        });
    }

    private static void download(final Model.Product p, final File dest, final ImageView view,
                                 final int w, final int h) {
        synchronized (DOWNLOADING) {
            if (DOWNLOADING.contains(p.id)) return;
            DOWNLOADING.add(p.id);
        }
        POOL.execute(new Runnable() {
            @Override public void run() {
                File tmp = null;
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(p.imgUrl).openConnection();
                    c.setConnectTimeout(4000);
                    c.setReadTimeout(6000);
                    c.setUseCaches(false);
                    c.setRequestProperty("User-Agent", "Yaqeen-Android");
                    if (c.getResponseCode() != 200) return;
                    tmp = new File(dest.getAbsolutePath() + ".tmp");
                    InputStream in = c.getInputStream();
                    OutputStream out = new FileOutputStream(tmp);
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    out.flush();
                    out.close();
                    in.close();
                    c.disconnect();
                    // Only keep a download that really is an image.
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(tmp.getAbsolutePath(), o);
                    if (o.outWidth <= 0 || o.outHeight <= 0) { tmp.delete(); return; }
                    clearOlder(p.id, dest);
                    if (!tmp.renameTo(dest)) { tmp.delete(); return; }
                    final Bitmap b = decodeFile(dest, w, h);
                    if (b == null) return;
                    final String key = keyOf(p, w, h);
                    cache().put(key, b);
                    MAIN.post(new Runnable() {
                        @Override public void run() {
                            if (key.equals(view.getTag())) {
                                view.setImageBitmap(b);
                                view.setAlpha(0f);
                                view.animate().alpha(1f).setDuration(200).start();
                            }
                        }
                    });
                } catch (Throwable t) {
                    if (tmp != null) tmp.delete();
                } finally {
                    synchronized (DOWNLOADING) { DOWNLOADING.remove(p.id); }
                }
            }
        });
    }

    private static void clearOlder(int id, File keep) {
        if (cacheDir == null) return;
        File[] all = cacheDir.listFiles();
        if (all == null) return;
        String prefix = "img_" + id + "_";
        for (File f : all) {
            if (f.getName().startsWith(prefix) && !f.getName().equals(keep.getName())) f.delete();
        }
    }

    private static Bitmap decodeAsset(String path, int w, int h) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream in = assets.open(path);
            BitmapFactory.decodeStream(in, null, bounds);
            in.close();
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sampleFor(bounds.outWidth, bounds.outHeight, w, h);
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            in = assets.open(path);
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            in.close();
            return b;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Bitmap decodeFile(File f, int w, int h) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), bounds);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sampleFor(bounds.outWidth, bounds.outHeight, w, h);
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static int sampleFor(int outW, int outH, int w, int h) {
        int sample = 1;
        while (outW / (sample * 2) >= w && outH / (sample * 2) >= h) sample *= 2;
        return sample;
    }
}
