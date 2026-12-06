package com.yaqeen.trade;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Decodes bundled product photos off the main thread, downsampled, with an LRU memory cache. */
public final class Img {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static LruCache<String, Bitmap> cache;
    private static AssetManager assets;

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

    public static void init(AssetManager am) { assets = am; }

    /** Loads assets/img/x.jpg into the view, decoding no larger than w x h pixels. */
    public static void load(final ImageView view, final String path, final int w, final int h, final int placeholder) {
        if (path == null || path.isEmpty()) {
            view.setImageResource(placeholder);
            return;
        }
        final String key = path + "@" + w + "x" + h;
        Bitmap hit = cache().get(key);
        if (hit != null) { view.setImageBitmap(hit); return; }
        view.setImageResource(placeholder);
        view.setTag(key);
        POOL.execute(new Runnable() {
            @Override public void run() {
                final Bitmap b = decode(path, w, h);
                if (b == null) return;
                cache().put(key, b);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (key.equals(view.getTag())) {
                            view.setImageBitmap(b);
                            view.setAlpha(0f);
                            view.animate().alpha(1f).setDuration(180).start();
                        }
                    }
                });
            }
        });
    }

    private static Bitmap decode(String path, int w, int h) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream in = assets.open(path);
            BitmapFactory.decodeStream(in, null, bounds);
            in.close();
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= w && bounds.outHeight / (sample * 2) >= h) sample *= 2;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            in = assets.open(path);
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            in.close();
            return b;
        } catch (Throwable t) {
            return null;
        }
    }
}
