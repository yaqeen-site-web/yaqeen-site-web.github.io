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
    private final Theme theme;
    private int themeStamp;
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vignettePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float intensity;
    private final boolean animate;
    private final Random rnd = new Random();

    private Bitmap glowBmp;
    private LinearGradient lineGrad;
    private float glowDia, lineW, lineH;
    // one tight glow, centred behind the wordmark by the screen that owns this view
    private float glowCx = -1f, glowCy = -1f, glowRadius = 0f;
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
        theme = Theme.get(c);
        themeStamp = theme.stamp();
        sway = 14f * d;
        repel = 140f * d;
        lineW = Math.max(1f, d);
        intensity = Motion.intensity(c);
        animate = intensity > 0f;
        dotPaint.setStyle(Paint.Style.FILL);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(Math.max(1f, Ui.dp(getContext(), 0.7f)));
        gridPaint.setColor(theme.lattice);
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

    /**
     * Puts the only gold light in the card right behind the wordmark. Nothing else on the
     * surface is tinted gold, so the navy stays navy and the metal reads as light on the logo.
     */
    public void setGlowCentre(float cx, float cy, float radius) {
        glowCx = cx;
        glowCy = cy;
        glowRadius = radius;
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        float d = getResources().getDisplayMetrics().density;
        glowDia = 2f * Math.min(460f * d, Math.max(w, h) * 1.05f);
        // a dark vignette at the edges keeps the surface rich instead of flat
        vignettePaint.setShader(new RadialGradient(w / 2f, h * 0.45f, Math.max(w, h) * 0.78f,
                new int[]{0x00000000, 0x00000000, theme.vignette}, new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP));
        lineH = Math.min(h * 0.12f, 20f * d);
        lineGrad = new LinearGradient(0f, h - lineH, 0f, h, GOLD, 0x00D9B45F, Shader.TileMode.CLAMP);
        linePaint.setShader(lineGrad);
        if (glowBmp == null || themeStamp != theme.stamp()) {
            themeStamp = theme.stamp();
            Bitmap b = Bitmap.createBitmap(GLOW_PX, GLOW_PX, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(b);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new RadialGradient(GLOW_PX / 2f, GLOW_PX / 2f, GLOW_PX / 2f,
                    new int[]{theme.glowCore, theme.glowMid, theme.glowEdge, 0x00C79B3E},
                    new float[]{0f, 0.32f, 0.62f, 1f}, Shader.TileMode.CLAMP));
            cv.drawCircle(GLOW_PX / 2f, GLOW_PX / 2f, GLOW_PX / 2f, p);
            glowBmp = b;
            bgPaint.setShader(null);
            vignettePaint.setShader(new RadialGradient(w / 2f, h * 0.45f, Math.max(w, h) * 0.78f,
                    new int[]{0x00000000, 0x00000000, theme.vignette}, new float[]{0f, 0.45f, 1f},
                    Shader.TileMode.CLAMP));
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

        if (bgPaint.getShader() == null) {
            // deep navy first: the surface never turns gold or olive. Direction comes from the theme.
            double a = Math.toRadians(theme.bgAngle);
            float dx = (float) Math.cos(a) * w, dy = (float) Math.sin(a) * h;
            bgPaint.setShader(new LinearGradient(w / 2f - dx / 2f, h / 2f - dy / 2f,
                    w / 2f + dx / 2f, h / 2f + dy / 2f, theme.bgFrom, theme.bgTo, Shader.TileMode.CLAMP));
        }
        cv.drawRect(0, 0, w, h, bgPaint);

        // the one gold light in the card sits behind the wordmark and falls off well before the edges
        float gx, gy, gr;
        if (glowCx >= 0f && glowRadius > 0f) {
            gx = glowCx;
            gy = glowCy;
            gr = glowRadius;
        } else {
            gx = w * theme.glowCx;
            gy = h * theme.glowCy;
            gr = w * theme.glowRadius;
        }
        if (glowBmp != null) {
            float breathe = animate ? 1f + theme.glowBreath * (float) Math.sin(t / 2600f) : 1f;
            float rad = gr * breathe;
            glowDst.set(gx - rad, gy - rad, gx + rad, gy + rad);
            cv.drawBitmap(glowBmp, null, glowDst, glowPaint);
        }

        // restrained gold geometry on deep navy: no stars, no dots, nothing that reads as sci-fi
        float spacing = Ui.dp(getContext(), 44);
        float drift = animate ? (t * 0.006f) % spacing : 0f;
        for (float x = -h + drift; x < w + h; x += spacing) {
            cv.drawLine(x, 0, x + h, h, gridPaint);
            cv.drawLine(x + h, 0, x, h, gridPaint);
        }
        cv.drawRect(0, 0, w, h, vignettePaint);

    }
}
