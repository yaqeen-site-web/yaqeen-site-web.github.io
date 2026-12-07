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
 * The wordmark with the site's gold shimmer: a bright band sweeps across the letters every 2.5
 * seconds, on top of the slow 5s halo the site also has (@keyframes gl). The sweep is done with a
 * shader and a matrix, so there is no allocation per frame.
 */
public final class ShimmerText extends TextView {
    private static final long SWEEP_MS = 2500L;
    private final LinearGradient grad;
    private final Matrix matrix = new Matrix();
    private final float intensity;
    private final boolean animate;
    private final long start;
    private final float radius;
    private int w;

    private final Runnable tick = new Runnable() {
        @Override public void run() { invalidate(); postOnAnimation(this); }
    };

    public ShimmerText(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        radius = 38f * d;
        intensity = Motion.intensity(c);
        animate = intensity > 0f;
        start = SystemClock.uptimeMillis();
        grad = new LinearGradient(0f, 0f, 1f, 0f, new int[]{
                Ui.GOLD, Ui.GOLD, 0xFFFFF6D0, Ui.GOLD_L, Ui.GOLD, Ui.GOLD},
                new float[]{0f, 0.34f, 0.5f, 0.56f, 0.72f, 1f}, Shader.TileMode.CLAMP);
    }

    @Override protected void onSizeChanged(int nw, int nh, int ow, int oh) {
        super.onSizeChanged(nw, nh, ow, oh);
        w = Math.max(1, nw);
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
        // sweep: the bright band crosses the word once every 2.5s
        float phase = (t % (SWEEP_MS / 1000f)) / (SWEEP_MS / 1000f);
        float span = w * 2.2f;
        matrix.setScale(w, 1f);
        matrix.postTranslate(-w * 0.6f + phase * span, 0f);
        grad.setLocalMatrix(matrix);
        p.setShader(grad);
        // halo, matching the site's 5s glow with its 1.6s delay
        float halo = 0.5f - 0.5f * (float) Math.cos(2.0 * Math.PI * (((t - 1.6f) % 5f + 5f) % 5f) / 5f);
        if (halo * intensity > 0.02f) {
            p.setShadowLayer(radius * halo, 0f, 0f, Ui.alpha(Ui.GOLD, 0.45f * halo * intensity));
        } else {
            p.clearShadowLayer();
        }
        super.onDraw(cv);
    }
}
