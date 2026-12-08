package com.yaqeen.trade;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Product detail: big photo with pinch zoom, facts, quantity stepper, add to cart. */
public final class ProductScreen {
    private final MainActivity a;
    private final Model.Product p;
    private int qty;
    private int sizeIdx = -1;
    private TextView priceView;

    public ProductScreen(MainActivity a, int productId) {
        this.a = a;
        this.p = Catalog.get(a).product(productId);
        this.qty = p == null ? 1 : p.min;
        if (p != null && !p.sizes.isEmpty()) {
            this.sizeIdx = Math.max(0, Store.get(a).sizeOf(p.id));
            if (this.sizeIdx >= p.sizes.size()) this.sizeIdx = 0;
        }
    }

    public View build() {
        boolean ar = Store.get(a).isArabic();
        if (p == null) {
            TextView t = Ui.text(a, Strings.t("no_results"), 14, Ui.TXT2);
            t.setGravity(Gravity.CENTER);
            return t;
        }
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG);

        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---------- photo
        FrameLayout photo = new FrameLayout(a);
        int h = Math.min(Ui.dp(a, 350),
                a.getResources().getDisplayMetrics().heightPixels * 42 / 100);
        photo.setBackgroundColor(0xFFFFFFFF);
        ZoomImage zi = new ZoomImage(a);
        int ip = Ui.dp(a, 16);
        zi.setPadding(ip, ip, ip, ip);
        photo.addView(zi, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        int screenW = a.getResources().getDisplayMetrics().widthPixels;
        if (TextUtils.isEmpty(p.img)) {
            photo.setBackgroundColor(Ui.SURF2);
            TextView mark = Ui.wordmark(a, 26);
            mark.setAlpha(0.7f);
            photo.addView(mark, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER));
        } else {
            Img.load(zi, p, screenW, h, android.R.color.transparent);
        }
        col.addView(photo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, h));

        // ---------- facts
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        int bp = Ui.dp(a, 16);
        body.setPadding(bp, bp, bp, bp);

        if (!TextUtils.isEmpty(p.brand)) {
            TextView brand = Ui.pill(a, p.brand, 10.5f, false);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            body.addView(brand, blp);
            body.addView(Ui.spacer(a, 10));
        }

        TextView name = Ui.label(a, p.name(ar), 17, Ui.TXT, true);
        name.setLineSpacing(Ui.dp(a, 2), 1f);
        body.addView(name);

        priceView = Ui.label(a, Ui.priceText(a, p, sizeIdx), 16,
                p.priceFor(sizeIdx) > 0 ? Ui.GOLD : Ui.MUTED, true);
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.topMargin = Ui.dp(a, 8);
        body.addView(priceView, prlp);

        if (!p.sizes.isEmpty()) {
            TextView sizeLbl = Ui.label(a, Strings.t("sizes"), 11, Ui.MUTED, false);
            LinearLayout.LayoutParams sllp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sllp.topMargin = Ui.dp(a, 12);
            body.addView(sizeLbl, sllp);
            HorizontalScrollView hs = new HorizontalScrollView(a);
            hs.setHorizontalScrollBarEnabled(false);
            final LinearLayout sizeRow = new LinearLayout(a);
            sizeRow.setOrientation(LinearLayout.HORIZONTAL);
            hs.addView(sizeRow, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (int i = 0; i < p.sizes.size(); i++) {
                final int idx = i;
                TextView chip = Ui.pill(a, p.sizes.get(i).name(ar), 11.5f, false);
                chip.setTag(Integer.valueOf(i));
                LinearLayout.LayoutParams clp2 = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp2.setMarginEnd(Ui.dp(a, 7));
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        sizeIdx = idx;
                        Store.get(a).setSize(p.id, idx);
                        priceView.setText(Ui.priceText(a, p, sizeIdx));
                        priceView.setTextColor(p.priceFor(sizeIdx) > 0 ? Ui.GOLD : Ui.MUTED);
                        styleSizes(sizeRow);
                    }
                });
                sizeRow.addView(chip, clp2);
            }
            LinearLayout.LayoutParams hrlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hrlp.topMargin = Ui.dp(a, 7);
            body.addView(hs, hrlp);
            styleSizes(sizeRow);
        }

        TextView desc = Ui.text(a, p.desc(ar), 12.5f, Ui.TXT2);
        desc.setLineSpacing(Ui.dp(a, 4), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = Ui.dp(a, 10);
        body.addView(desc, dlp);

        LinearLayout facts = new LinearLayout(a);
        facts.setOrientation(LinearLayout.VERTICAL);
        facts.setBackground(Ui.roundStroke(Ui.SURF, 14, Ui.LINE, 1, a));
        int fp = Ui.dp(a, 13);
        facts.setPadding(fp, fp, fp, fp);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(a, 16);
        // "الحد الأدنى للطلب: 20 قطعة" — the number and the unit once, nothing repeated
        facts.addView(factRow(Strings.t("min_order"), p.min + " " + p.unitFor(p.min, ar)));
        if (!TextUtils.isEmpty(p.brand)) facts.addView(factRow(Strings.t("brand"), p.brand));
        body.addView(facts, flp);

        TextView zoomHint = Ui.text(a, Strings.t("zoom_hint"), 10.5f, Ui.MUTED);
        zoomHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        zlp.topMargin = Ui.dp(a, 12);
        body.addView(zoomHint, zlp);

        col.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrap.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // ---------- bottom action bar
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Ui.BG2);
        int bpp = Ui.dp(a, 12), bpv = Ui.dp(a, 10);
        bar.setPadding(bpp, bpv, bpp, bpv);

        final TextView qtyView = Ui.label(a, String.valueOf(qty), 15, Ui.TXT, true);
        qtyView.setGravity(Gravity.CENTER);
        LinearLayout step = new LinearLayout(a);
        step.setOrientation(LinearLayout.HORIZONTAL);
        step.setGravity(Gravity.CENTER_VERTICAL);
        step.setBackground(Ui.roundStroke(Ui.SURF2, 14, Ui.LINE, 1, a));
        ImageView minus = Ui.icon(a, R.drawable.ic_minus, Ui.GOLD, 16);
        ImageView plus = Ui.icon(a, R.drawable.ic_plus, Ui.GOLD, 16);
        minus.setPadding(Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9));
        plus.setPadding(Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9));
        minus.setBackground(Ui.ripple(a, Ui.round(Color.TRANSPARENT, 12, a)));
        plus.setBackground(Ui.ripple(a, Ui.round(Color.TRANSPARENT, 12, a)));
        step.addView(minus, new LinearLayout.LayoutParams(Ui.dp(a, 34), Ui.dp(a, 34)));
        step.addView(qtyView, new LinearLayout.LayoutParams(Ui.dp(a, 34), Ui.dp(a, 34)));
        step.addView(plus, new LinearLayout.LayoutParams(Ui.dp(a, 34), Ui.dp(a, 34)));
        minus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                qty = Math.max(p.min, qty - 1);
                qtyView.setText(String.valueOf(qty));
            }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                qty = Math.min(9999, qty + 1);
                qtyView.setText(String.valueOf(qty));
            }
        });
        bar.addView(step, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(a, 46)));

        TextView add = Ui.label(a, Strings.t("add_to_cart"), 13.5f, Ui.BG, true);
        add.setGravity(Gravity.CENTER);
        add.setBackground(Ui.ripple(a, Ui.round(Ui.GOLD, 14, a)));
        add.setClickable(true);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, Ui.dp(a, 46), 1f);
        alp.setMarginStart(Ui.dp(a, 10));
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Store.get(a).add(p.id, qty);
                a.toast(Strings.t("added"));
            }
        });
        bar.addView(add, alp);
        wrap.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // back button floats over the photo
        ImageView back = Ui.icon(a, R.drawable.ic_back, Ui.TXT, 19);
        back.setBackground(Ui.round(0xCC0A0F1C, 20, a));
        back.setPadding(Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.back(); }
        });
        FrameLayout.LayoutParams blp2 = new FrameLayout.LayoutParams(
                Ui.dp(a, 36), Ui.dp(a, 36), Gravity.TOP | Gravity.START);
        blp2.topMargin = Ui.dp(a, 12);
        blp2.setMarginStart(Ui.dp(a, 12));
        photo.addView(back, blp2);

        // share this exact item to WhatsApp: item, size and the quantity on screen
        ImageView share = Ui.icon(a, R.drawable.ic_whatsapp, Ui.GOLD, 18);
        share.setBackground(Ui.round(0xCC0A0F1C, 20, a));
        share.setPadding(Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8));
        share.setContentDescription(Strings.t("share_item"));
        share.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String sz = sizeIdx >= 0 ? p.sizeName(sizeIdx, ar) : "";
                Share.send(a, p, qty, sz);
            }
        });
        FrameLayout.LayoutParams shlp = new FrameLayout.LayoutParams(
                Ui.dp(a, 36), Ui.dp(a, 36), Gravity.TOP | Gravity.END);
        shlp.topMargin = Ui.dp(a, 12);
        shlp.setMarginEnd(Ui.dp(a, 12));
        photo.addView(share, shlp);
        return wrap;
    }

    private void styleSizes(LinearLayout row) {
        for (int i = 0; i < row.getChildCount(); i++) {
            TextView chip = (TextView) row.getChildAt(i);
            boolean on = ((Integer) chip.getTag()).intValue() == sizeIdx;
            chip.setTextColor(on ? Ui.BG : Ui.GOLD_L);
            chip.setBackground(on
                    ? Ui.ripple(a, Ui.round(Ui.GOLD, 22, a))
                    : Ui.ripple(a, Ui.roundStroke(0x14D9B45F, 22, Ui.LINE, 1, a)));
        }
    }

    private View factRow(String k, String v) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, Ui.dp(a, 5), 0, Ui.dp(a, 5));
        TextView kt = Ui.text(a, k, 12, Ui.MUTED);
        TextView vt = Ui.label(a, v, 12, Ui.TXT, true);
        row.addView(kt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(vt);
        return row;
    }
}
