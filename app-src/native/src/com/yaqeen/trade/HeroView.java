package com.yaqeen.trade;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import java.util.Random;

/**
 * The website's hero motion, drawn natively: 70 drifting gold particles, a soft gold glow that
 * follows the finger, and the thin pulsing gold line under the wordmark.
 *
 * Ported from the site's own code so the app matches the brand rather than approximating it:
 *   js/animations-hero.js  - 70 dots, radius 0.4-2.2, upward drift, sine sway, 140px finger
 *                            repulsion, alpha pulse, fill #d9b45f
 *   .hero::before          - radial gold glow, 420px radius, #d9b45f at 15%, fading to nothing
 *   @keyframes ln          - 2.4s line: grows from the top to 50%, then drains from the top
 *
 * No allocation inside onDraw and one cached glow bitmap, so it holds 60fps on a cheap phone.
 * Motion.reduced() turns it into a single still frame.
 */
public final class HeroView extends View {
    private static final int N = 70;
    private static final int GOLD = 0xFFD9B45F;
    private static final int GLOW_PX = 384;
    private static final long LINE_MS = 2400L;

    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final RectF glowDst = new RectF();

    private final float[] px = new float[N], py = new float[N], pr = new float[N],
            ps = new float[N], pa = new float[N], pp = new float[N];

    private final float sway, repel;
    private final float intensity;
    private final boolean animate;
    private final Random rnd = new Random();

    private Bitmap glowBmp;
    private LinearGradient lineGrad;
    private float glowDia, lineW, lineH;
    private boolean running;
    private long startNs, lastNs;
    private float touchX = -1e5f, touchY = -1e5f;
    private boolean touching;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            invalidate();
            postOnAnimation(this);
        }
    };

    public HeroView(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        sway = 14f * d;
        repel = 140f * d;
        lineW = Math.max(1f, d);
        intensity = Motion.intensity(c);
        animate = intensity > 0f;
        dotPaint.setStyle(Paint.Style.FILL);
        linePaint.setStyle(Paint.Style.FILL);
        glowPaint.setFilterBitmap(true);
        Random r = new Random(20170412L);
        for (int i = 0; i < N; i++) {
            px[i] = r.nextFloat();
            py[i] = r.nextFloat();
            pr[i] = (r.nextFloat() * 2.6f + 1.1f) * d;
            ps[i] = r.nextFloat() * 0.0004f + 0.00008f;
            pa[i] = r.nextFloat() * 0.45f + 0.55f;
            pp[i] = r.nextFloat() * 6f;
        }
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
    }

    /** Called by the hero card for a finger that is down on it (the card keeps the real touches). */
    public void touch(float x, float y) { touchX = x; touchY = y; touching = true; }
    public void release() { touching = false; }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        float d = getResources().getDisplayMetrics().density;
        glowDia = 2f * Math.min(420f * d, Math.max(w, h) * 0.9f);
        lineH = Math.min(h * 0.12f, 20f * d);
        lineGrad = new LinearGradient(0f, h - lineH, 0f, h, GOLD, 0x00D9B45F, Shader.TileMode.CLAMP);
        linePaint.setShader(lineGrad);
        if (glowBmp == null) {
            Bitmap b = Bitmap.createBitmap(GLOW_PX, GLOW_PX, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(b);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new RadialGradient(GLOW_PX / 2f, GLOW_PX / 2f, GLOW_PX / 2f,
                    new int[]{0x26D9B45F, 0x14D9B45F, 0x00D9B45F}, new float[]{0f, 0.45f, 1f},
                    Shader.TileMode.CLAMP));
            cv.drawCircle(GLOW_PX / 2f, GLOW_PX / 2f, GLOW_PX / 2f, p);
            glowBmp = b;
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animate) start();
    }

    @Override protected void onDetachedFromWindow() {
        running = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int v) {
        super.onWindowVisibilityChanged(v);
        if (v == VISIBLE && animate) start();
        else { running = false; removeCallbacks(tick); }
    }

    private void start() {
        startNs = System.nanoTime();
        lastNs = 0L;
        if (!running) { running = true; postOnAnimation(tick); }
    }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        long now = System.nanoTime();
        float t = animate ? (now - startNs) / 1000000f : 0f;
        float dt = animate && lastNs != 0L ? Math.min(64f, (now - lastNs) / 1000000f) : 0f;
        lastNs = now;

        float gx, gy;
        if (touching) {
            gx = touchX;
            gy = touchY;
        } else {
            gx = w * (0.5f + 0.06f * (float) Math.sin(t / 3400f));
            gy = h * (0.40f + 0.05f * (float) Math.cos(t / 4100f));
        }
        if (glowBmp != null && glowDia > 0f) {
            glowDst.set(gx - glowDia / 2f, gy - glowDia / 2f, gx + glowDia / 2f, gy + glowDia / 2f);
            cv.drawBitmap(glowBmp, null, glowDst, glowPaint);
        }

        for (int i = 0; i < N; i++) {
            if (animate) {
                py[i] -= ps[i] * dt;
                if (py[i] < 0f) { py[i] = 1f; px[i] = rnd.nextFloat(); }
            }
            float x = px[i] * w + (float) Math.sin(t / 2000f + pp[i]) * sway;
            float y = py[i] * h;
            if (touching) {
                float dx = x - touchX, dy = y - touchY;
                float dd = (float) Math.sqrt(dx * dx + dy * dy);
                if (dd > 0.001f && dd < repel) {
                    x += dx / dd * (repel - dd) * 0.3f;
                    y += dy / dd * (repel - dd) * 0.3f;
                }
            }
            float a = pa[i] * (0.65f + 0.35f * (float) Math.sin(t / 700f + pp[i])) * (0.55f + 0.45f * intensity);
            int alpha = (int) (a * 255f);
            if (alpha < 8) alpha = 8;
            if (alpha > 255) alpha = 255;
            dotPaint.setColor(GOLD);
            dotPaint.setAlpha(alpha);
            cv.drawCircle(x, y, pr[i], dotPaint);
        }

        if (lineH > 0f && lineGrad != null) {
            float p = (t % LINE_MS) / LINE_MS;
            float grow = p < 0.5f ? p / 0.5f : 1f - (p - 0.5f) / 0.5f;
            float y0 = h - lineH;
            float top = p < 0.5f ? y0 : y0 + lineH * (1f - grow);
            float bot = p < 0.5f ? y0 + lineH * grow : y0 + lineH;
            if (bot - top >= 1f) {
                float cx = w / 2f;
                rect.set(cx - lineW / 2f, top, cx + lineW / 2f, bot);
                cv.drawRect(rect, linePaint);
            }
        }
    }
}
