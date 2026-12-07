package com.yaqeen.trade;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * The hero's product marquee: small cards of real catalogue products, sliding at a steady speed and
 * looping without a visible jump. Driven by postOnAnimation and the clock, never by the system
 * animator scale, so it moves on the first frame on every phone.
 */
public final class ProductStrip extends FrameLayout {

    private static final float SPEED_DP = 26f;   // dp per second
    private static final int COPIES = 3;

    private final LinearLayout track;
    private final boolean rtl;
    private long startNs;
    private boolean running;
    private int setWidth;
    private int perCopy;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            step();
            postOnAnimation(this);
        }
    };

    public ProductStrip(MainActivity a, List<Model.Product> items, boolean arabic) {
        super(a);
        this.rtl = arabic;
        setClipChildren(true);
        setClipToPadding(true);
        setWillNotDraw(true);

        track = new LinearLayout(a);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setGravity(Gravity.CENTER_VERTICAL);
        addView(track, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        int n = Math.min(items.size(), 10);
        perCopy = n;
        for (int copy = 0; copy < COPIES; copy++) {
            for (int i = 0; i < n; i++) track.addView(card(a, items.get(i), arabic));
        }
    }

    private View card(MainActivity a, Model.Product p, boolean ar) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(a, 66), Ui.dp(a, 62));
        lp.setMarginEnd(Ui.dp(a, 8));
        box.setLayoutParams(lp);

        ImageView img = new ImageView(a);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        img.setBackground(Ui.round(Ui.SURF2, 9, a));
        img.setClipToOutline(true);
        Img.load(img, p, Ui.dp(a, 40), Ui.dp(a, 40), android.R.color.transparent);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(a, 40), Ui.dp(a, 40));
        box.addView(img, ilp);

        TextView name = Ui.text(a, p.name(ar), 9, Ui.MUTED);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(Ui.dp(a, 62),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(a, 3);
        nlp.bottomMargin = Ui.dp(a, 2);
        name.setPadding(0, 0, 0, Ui.dp(a, 1));
        box.addView(name, nlp);
        return box;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startNs = System.nanoTime();
        if (!running) { running = true; postOnAnimation(tick); }
    }

    @Override protected void onDetachedFromWindow() {
        running = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    private void step() {
        if (!running) return;
        if (setWidth <= 0) {
            if (perCopy <= 0 || track.getChildCount() < perCopy) return;
            int w = 0;
            for (int i = 0; i < perCopy; i++) w += track.getChildAt(i).getWidth();
            if (w <= 0) return;
            setWidth = w;
        }
        float elapsed = (System.nanoTime() - startNs) / 1e9f;
        float speed = Ui.dp(getContext(), SPEED_DP);
        float off = (elapsed * speed) % setWidth;
        track.setTranslationX(rtl ? off : -off);
    }
}
