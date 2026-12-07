package com.yaqeen.trade;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * The brand strip under the hero, the same idea as the site's .ptrack marquee: one line of names
 * that scrolls without ever jumping, drawn twice so the loop is seamless. Cheap: one text draw
 * per copy, no allocation inside onDraw.
 */
public final class BrandStrip extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String text;
    private final float speedPxPerSec;
    private float textW;
    private float offset;
    private long lastNs;
    private boolean running;

    private final Runnable tick = new Runnable() {
        @Override public void run() { if (!running) return; invalidate(); postOnAnimation(this); }
    };

    public BrandStrip(Context c, String[] items) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        paint.setColor(Ui.GOLD_D);
        paint.setTextSize(11f * c.getResources().getDisplayMetrics().scaledDensity);
        paint.setTypeface(Ui.SANS_B);
        StringBuilder sb = new StringBuilder();
        for (String s : items) {
            if (s == null || s.trim().isEmpty()) continue;
            sb.append(s.trim()).append("   \u25c6   ");
        }
        text = sb.toString();
        speedPxPerSec = 26f * d;
        setWillNotDraw(false);
        setClickable(false);
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        textW = Math.max(1f, paint.measureText(text));
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        lastNs = 0L;
        postOnAnimation(tick);
    }

    @Override protected void onDetachedFromWindow() {
        running = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas cv) {
        if (textW <= 1f || text.isEmpty()) return;
        long now = System.nanoTime();
        float dt = lastNs == 0L ? 0f : Math.min(0.064f, (now - lastNs) / 1e9f);
        lastNs = now;
        offset += speedPxPerSec * dt * Motion.intensity(getContext());
        if (offset >= textW) offset -= textW;
        float y = getHeight() * 0.5f - (paint.descent() + paint.ascent()) * 0.5f;
        for (float x = -offset; x < getWidth(); x += textW) {
            cv.drawText(text, x, y, paint);
        }
    }
}
