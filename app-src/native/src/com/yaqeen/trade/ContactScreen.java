package com.yaqeen.trade;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Contact tab: about the company, WhatsApp, the language switch and the credit. */
public final class ContactScreen {
    private final MainActivity a;

    public ContactScreen(MainActivity a) { this.a = a; }

    public View build() {
        boolean ar = Store.get(a).isArabic();
        ScrollView sv = new ScrollView(a);
        sv.setBackgroundColor(Ui.BG);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(a, 16);
        col.setPadding(p, p, p, p);
        sv.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // brand block
        LinearLayout brand = new LinearLayout(a);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF101C38, 0xFF0A0F1C});
        bg.setCornerRadius(Ui.dp(a, 20));
        bg.setStroke(Math.max(1, Ui.dp(a, 1)), Ui.LINE);
        brand.setBackground(bg);
        int bp = Ui.dp(a, 18);
        brand.setPadding(bp, bp, bp, bp);
        brand.addView(Ui.wordmark(a, 25));
        TextView tag = Ui.label(a, Strings.t("tagline"), 11.5f, Ui.GOLD_L, true);
        tag.setGravity(Gravity.CENTER);
        tag.setLineSpacing(Ui.dp(a, 2), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(a, 10);
        brand.addView(tag, tlp);
        col.addView(brand);

        // about
        col.addView(Ui.spacer(a, 16));
        col.addView(Ui.label(a, Strings.t("about"), 15, Ui.TXT, true));
        TextView body = Ui.text(a, Strings.t("about_body"), 12.5f, Ui.TXT2);
        body.setLineSpacing(Ui.dp(a, 4), 1f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(a, 8);
        col.addView(body, blp);

        // whatsapp
        LinearLayout wa = new LinearLayout(a);
        wa.setOrientation(LinearLayout.HORIZONTAL);
        wa.setGravity(Gravity.CENTER);
        wa.setBackground(Ui.ripple(a, Ui.round(Ui.WA, 14, a)));
        wa.setClickable(true);
        int wp = Ui.dp(a, 16), wv = Ui.dp(a, 13);
        wa.setPadding(wp, wv, wp, wv);
        ImageView wicon = Ui.icon(a, R.drawable.ic_whatsapp, Color.WHITE, 20);
        wa.addView(wicon, new LinearLayout.LayoutParams(Ui.dp(a, 20), Ui.dp(a, 20)));
        wa.addView(Ui.hspacer(a, 9));
        wa.addView(Ui.label(a, Strings.t("wa_chat"), 13.5f, Color.WHITE, true));
        LinearLayout.LayoutParams walp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        walp.topMargin = Ui.dp(a, 18);
        wa.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                a.sendWhatsApp(Strings.t("order_subject"));
            }
        });
        col.addView(wa, walp);

        // in-app chat with the store
        LinearLayout chat = new LinearLayout(a);
        chat.setOrientation(LinearLayout.HORIZONTAL);
        chat.setGravity(Gravity.CENTER);
        chat.setBackground(Ui.ripple(a, Ui.roundStroke(Ui.SURF2, 14, Ui.LINE, 1, a)));
        chat.setClickable(true);
        chat.setPadding(wp, wv, wp, wv);
        chat.addView(Ui.label(a, Strings.t("chat_btn"), 13.5f, Ui.GOLD, true));
        LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chlp.topMargin = Ui.dp(a, 10);
        chat.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.showChat(); }
        });
        col.addView(chat, chlp);

        // language
        col.addView(Ui.spacer(a, 22));
        col.addView(Ui.label(a, Strings.t("language"), 15, Ui.TXT, true));
        LinearLayout langs = new LinearLayout(a);
        langs.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(a, 10);
        TextView arBtn = seg(Strings.t("arabic"), ar);
        TextView enBtn = seg(Strings.t("english"), !ar);
        arBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Store.get(a).setArabic(true);
                a.onLanguageChanged();
            }
        });
        enBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Store.get(a).setArabic(false);
                a.onLanguageChanged();
            }
        });
        LinearLayout.LayoutParams seg1 = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        seg1.setMarginEnd(Ui.dp(a, 8));
        langs.addView(arBtn, seg1);
        langs.addView(enBtn, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(langs, llp);

        // credit
        col.addView(Ui.spacer(a, 26));
        col.addView(Ui.divider(a));
        col.addView(Ui.spacer(a, 14));
        TextView dev = Ui.text(a, Strings.t("developer") + ": Web Developer / Ali Gaballah", 11, Ui.MUTED);
        dev.setGravity(Gravity.CENTER);
        col.addView(dev, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView ver = Ui.label(a, Strings.t("version") + ": " + a.versionLabel(), 12, Ui.TXT2, true);
        ver.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.topMargin = Ui.dp(a, 5);
        col.addView(ver, vlp);
        return sv;
    }

    private TextView seg(String label, boolean on) {
        TextView t = Ui.label(a, label, 13, on ? Ui.BG : Ui.GOLD_L, true);
        t.setGravity(Gravity.CENTER);
        int p = Ui.dp(a, 12);
        t.setPadding(p, p, p, p);
        t.setBackground(on ? Ui.ripple(a, Ui.round(Ui.GOLD, 12, a))
                : Ui.ripple(a, Ui.roundStroke(0x14D9B45F, 12, Ui.LINE, 1, a)));
        return t;
    }
}
