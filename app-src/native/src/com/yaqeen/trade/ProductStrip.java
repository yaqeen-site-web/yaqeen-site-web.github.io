package com.yaqeen.trade;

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
 * The hero's product marquee, matched to the live site's ticker: 74dp cards, 12dp gaps, a 14dp
 * radius white card with the photo contained inside, and the product name on a dark gold pill.
 * The site runs one full set past the seam in 52s at 14 cards, about 23.2px per second; this uses
 * the same speed in dp. Driven by postOnAnimation and the clock, never by the animator scale, so
 * it moves on the first frame on every phone.
 */
public final class ProductStrip extends FrameLayout {

    private static final float SPEED_DP = 23.2f;
    private static final int CARD_DP = 74;
    private static final int GAP_DP = 12;
    private static final int COPIES = 2;

    private final LinearLayout track;
    private long startNs;
    private boolean running;
    private int setWidth;

    private final Runnable tick = new Runnable() {
        @Override public void run() { step(); postOnAnimation(this); }
    };

    public ProductStrip(MainActivity a, List<Model.Product> items, boolean arabic) {
        super(a);
        setClipChildren(true);
        setClipToPadding(true);
        setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        track = new LinearLayout(a);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        track.setGravity(Gravity.CENTER_VERTICAL);
        addView(track, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        int n = Math.min(items.size(), 14);
        for (int copy = 0; copy < COPIES; copy++) {
            for (int i = 0; i < n; i++) track.addView(card(a, items.get(i), arabic, i == 0 && copy == 0));
        }
    }

    private View card(final MainActivity a, final Model.Product p, final boolean ar, boolean first) {
        FrameLayout box = new FrameLayout(a);
        int size = Ui.dp(a, CARD_DP);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginStart(Ui.dp(a, GAP_DP));
        box.setLayoutParams(lp);

        ImageView img = new ImageView(a);
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        img.setBackground(Ui.round(0xFFFFFFFF, 14, a));
        img.setClipToOutline(true);
        int inset = Ui.dp(a, 4);
        img.setPadding(inset, inset, inset, inset);
        Img.load(img, p, size, size, android.R.color.transparent);
        box.addView(img, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView cap = Ui.text(a, p.name(ar), 8.5f, 0xFFF3D98B);
        cap.setSingleLine(true);
        cap.setEllipsize(TextUtils.TruncateAt.END);
        cap.setGravity(Gravity.CENTER);
        cap.setBackground(Ui.round(0xB8060A14, 5, a));
        int cp = Ui.dp(a, 3), ch = Ui.dp(a, 4);
        cap.setPadding(ch, cp, ch, cp);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.gravity = Gravity.BOTTOM;
        clp.setMargins(Ui.dp(a, 4), 0, Ui.dp(a, 4), Ui.dp(a, 5));
        box.addView(cap, clp);

        // a tap on a card opens that product, like the grid does
        box.setClickable(true);
        box.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.openProduct(p.id); }
        });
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
            int n = track.getChildCount() / COPIES;
            if (n <= 0) return;
            int w = 0;
            for (int i = 0; i < n; i++) w += track.getChildAt(i).getWidth() + Ui.dp(getContext(), GAP_DP);
            if (w <= 0) return;
            setWidth = w;
        }
        float elapsed = (System.nanoTime() - startNs) / 1e9f;
        float speed = Ui.dp(getContext(), SPEED_DP);
        track.setTranslationX(-((elapsed * speed) % setWidth));
    }
}
