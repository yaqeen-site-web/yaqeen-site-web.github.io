package com.yaqeen.trade;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.SystemClock;
import android.widget.TextView;

/**
 * The YAQEEN wordmark as polished metal against deep navy.
 *
 * Three clock-driven passes: the letterforms are filled with a steep champagne-to-deep-bronze
 * gradient (bright highlight, hard shadow, reflected light at the foot), a thin bright edge is
 * laid on the top of each stroke so the metal catches light, and a narrow specular band sweeps
 * across on a slow loop. A soft gold halo breathes underneath.
 *
 * Every colour and stop comes from Theme, so the metal can be retuned from the published
 * theme.json without a new build.
 */
public final class ShimmerText extends TextView {
    private static final long SWEEP_MS = 3600L;
    private static final long HALO_MS = 5000L;

    private final Theme theme;
    private final LinearGradient metal;
    private final LinearGradient edge;
    private final LinearGradient spec;
    private final Matrix matrix = new Matrix();
    private final float intensity;
    private final boolean animate;
    private final long start;
    private final float radius;
    private int w, h;

    private final Runnable tick = new Runnable() {
        @Override public void run() { invalidate(); postOnAnimation(this); }
    };

    public ShimmerText(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        theme = Theme.get(c);
        radius = theme.haloRadiusDp * d;
        intensity = Math.max(0.35f, Motion.intensity(c));
        animate = Motion.intensity(c) > 0f;
        start = SystemClock.uptimeMillis();
        metal = new LinearGradient(0f, 0f, 0f, 1f, theme.metal, theme.metalAt, Shader.TileMode.CLAMP);
        int edgeColor = theme.edgeColor;
        edge = new LinearGradient(0f, 0f, 0f, 1f, new int[]{
                0x00FFFFFF, edgeColor, 0x00FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.07f, 0.20f, 1f}, Shader.TileMode.CLAMP);
        int sc = theme.sweepColor;
        spec = new LinearGradient(0f, 0f, 1f, 0f, new int[]{
                0x00FFFDF5, 0x00FFFDF5, sc, 0x00FFFDF5, 0x00FFFDF5},
                new float[]{0f, 0.42f, 0.5f, 0.58f, 1f}, Shader.TileMode.CLAMP);
    }

    @Override protected void onSizeChanged(int nw, int nh, int ow, int oh) {
        super.onSizeChanged(nw, nh, ow, oh);
        w = Math.max(1, nw);
        h = Math.max(1, nh);
        // the metal runs across the full height of the glyphs, not the padding box
        Matrix m = new Matrix();
        m.setScale(1f, h);
        metal.setLocalMatrix(m);
        edge.setLocalMatrix(m);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animate) postOnAnimation(tick);
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas cv) {
        Paint p = getPaint();
        float t = animate ? (SystemClock.uptimeMillis() - start) / 1000f : 0f;

        // pass 1: the metal itself, with the breathing halo behind the letters
        p.setShader(metal);
        float halo = 0.5f - 0.5f * (float) Math.cos(2.0 * Math.PI * (((t - 1.6f) % 5f + 5f) % 5f) / (HALO_MS / 1000f));
        float glow = Math.max(0.35f, halo) * intensity;
        if (glow > 0.02f) {
            p.setShadowLayer(radius * glow, 0f, Ui.dp(getContext(), 0.6f),
                    Ui.alpha(theme.haloColor, 0.55f * glow));
        } else {
            p.clearShadowLayer();
        }
        super.onDraw(cv);

        // pass 2: the thin bright edge on the top of each stroke
        p.clearShadowLayer();
        p.setShader(edge);
        super.onDraw(cv);

        // pass 3: the specular sweep across the same glyphs
        if (animate) {
            float phase = (t % (SWEEP_MS / 1000f)) / (SWEEP_MS / 1000f);
            matrix.setScale(w * 1.4f, 1f);
            matrix.postTranslate(-w * 0.7f + phase * w * 2.0f, 0f);
            spec.setLocalMatrix(matrix);
            p.setShader(spec);
            super.onDraw(cv);
        }
        p.setShader(null);
    }
}
