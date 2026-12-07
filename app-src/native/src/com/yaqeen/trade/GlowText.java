package com.yaqeen.trade;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.widget.TextView;

/**
 * The gold wordmark with the site's slow halo: @keyframes gl is a 5s loop with a 1.6s delay that
 * grows a 38px gold shadow to 40% opacity at the midpoint and back to nothing.
 */
public final class GlowText extends TextView {
    private final float radius;
    private final boolean animate;
    private final long start;

    private final Runnable tick = new Runnable() {
        @Override public void run() { invalidate(); postOnAnimation(this); }
    };

    public GlowText(Context c) {
        super(c);
        radius = 38f * c.getResources().getDisplayMetrics().density;
        animate = !Motion.reduced(c);
        start = SystemClock.uptimeMillis();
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
        float p = 0f;
        if (animate) {
            float t = ((SystemClock.uptimeMillis() - start) / 1000f - 1.6f) % 5f;
            if (t < 0f) t += 5f;
            p = 0.5f - 0.5f * (float) Math.cos(2.0 * Math.PI * t / 5f);
        }
        getPaint().clearShadowLayer();
        if (p > 0.02f) {
            getPaint().setShadowLayer(radius * p, 0f, 0f, Ui.alpha(Ui.GOLD, 0.40f * p));
        }
        super.onDraw(cv);
    }
}
