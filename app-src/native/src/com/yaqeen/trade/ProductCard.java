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

/** One product tile used by every grid in the app. */
public final class ProductCard {

    private ProductCard() {}

    public static View build(final MainActivity a, final Model.Product p) {
        boolean ar = Store.get(a).isArabic();
        int pad = Ui.dp(a, 1);

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.roundStroke(Ui.SURF, 16, Ui.LINE, 1, a));
        card.setClipToOutline(true);
        card.setForeground(Ui.ripple(a, Ui.round(Color.TRANSPARENT, 16, a)));
        card.setClickable(true);

        // ---- photo (white plate keeps the cut-out product photos looking like the site)
        FrameLayout plate = new FrameLayout(a);
        plate.setBackgroundColor(0xFFFFFFFF);
        int imgH = Ui.dp(a, 122);
        ImageView iv = new ImageView(a);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int ip = Ui.dp(a, 9);
        iv.setPadding(ip, ip, ip, ip);
        plate.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        int screenW = a.getResources().getDisplayMetrics().widthPixels;
        int wantW = Math.max(200, screenW / 2 - Ui.dp(a, 24));
        if (TextUtils.isEmpty(p.img)) {
            plate.setBackgroundColor(Ui.SURF2);
            TextView mark = Ui.wordmark(a, 15);
            mark.setAlpha(0.75f);
            plate.addView(mark, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER));
        } else {
            Img.load(iv, p, wantW, imgH, android.R.color.transparent);
        }
        card.addView(plate, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, imgH));

        // ---- text
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        int bp = Ui.dp(a, 9);
        body.setPadding(bp, bp, bp, Ui.dp(a, 10));

        TextView name = Ui.label(a, p.name(ar), 12, Ui.TXT, false);
        name.setMaxLines(2);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setLineSpacing(Ui.dp(a, 1), 1f);
        body.addView(name);

        if (!TextUtils.isEmpty(p.brand)) {
            TextView brand = Ui.label(a, p.brand, 10, Ui.MUTED, false);
            brand.setMaxLines(1);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = Ui.dp(a, 4);
            body.addView(brand, blp);
        }

        TextView price = Ui.label(a, Ui.priceText(a, p, -1), 11.5f,
                p.price > 0 ? Ui.GOLD : Ui.MUTED, true);
        price.setMaxLines(1);
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.topMargin = Ui.dp(a, 5);
        body.addView(price, prlp);

        LinearLayout meta = new LinearLayout(a);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(a, 7);

        TextView min = Ui.label(a, Strings.t("min_order") + " " + p.min + " " + p.unit(ar),
                9.5f, Ui.GOLD_D, false);
        min.setMaxLines(1);
        min.setEllipsize(TextUtils.TruncateAt.END);
        meta.addView(min, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int qty = Store.get(a).qtyOf(p.id);
        if (qty > 0) {
            TextView inCart = Ui.label(a, "×" + qty, 9.5f, Ui.BG, true);
            inCart.setGravity(Gravity.CENTER);
            inCart.setBackground(Ui.round(Ui.GOLD, 8, a));
            int h = Ui.dp(a, 17);
            inCart.setPadding(Ui.dp(a, 6), 0, Ui.dp(a, 6), 0);
            meta.addView(inCart, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, h));
        }
        body.addView(meta, mlp);

        card.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.openProduct(p.id); }
        });
        return card;
    }
}
