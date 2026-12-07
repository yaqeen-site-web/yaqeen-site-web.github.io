package com.yaqeen.trade;

import android.graphics.Color;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Map;

/** Cart tab: the order lines, the order form, and the WhatsApp hand-off. */
public final class CartScreen {
    private final MainActivity a;
    private final Model cat;
    private EditText nameIn, phoneIn, addrIn, notesIn;

    public CartScreen(MainActivity a) {
        this.a = a;
        this.cat = Catalog.get(a);
    }

    public View build() {
        boolean ar = Store.get(a).isArabic();
        Store store = Store.get(a);
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG);

        if (store.cartLines() == 0) {
            LinearLayout empty = new LinearLayout(a);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setGravity(Gravity.CENTER);
            int p = Ui.dp(a, 24);
            empty.setPadding(p, p, p, p);
            empty.addView(Ui.icon(a, R.drawable.ic_cart, Ui.GOLD, 46),
                    new LinearLayout.LayoutParams(Ui.dp(a, 46), Ui.dp(a, 46)));
            TextView t = Ui.label(a, Strings.t("cart_empty"), 16, Ui.TXT, true);
            t.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(a, 16);
            empty.addView(t, tlp);
            TextView s = Ui.text(a, Strings.t("cart_empty_sub"), 12, Ui.MUTED);
            s.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = Ui.dp(a, 6);
            empty.addView(s, slp);
            TextView browse = Ui.pill(a, Strings.t("browse"), 13, true);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = Ui.dp(a, 18);
            blp.gravity = Gravity.CENTER_HORIZONTAL;
            browse.setPadding(Ui.dp(a, 22), Ui.dp(a, 11), Ui.dp(a, 22), Ui.dp(a, 11));
            browse.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { a.goTab(MainActivity.TAB_CATS); }
            });
            empty.addView(browse, blp);
            wrap.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return wrap;
        }

        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.setFillViewport(true);
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(a, 14);
        col.setPadding(p, p, p, p);
        sv.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = Ui.label(a, Strings.t("cart_title"), 18, Ui.TXT, true);
        col.addView(title);
        TextView total = Ui.text(a, Strings.t("total_items") + ": " + store.cartCount(), 11.5f, Ui.MUTED);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(a, 4);
        tlp.bottomMargin = Ui.dp(a, 12);
        col.addView(total, tlp);

        for (Map.Entry<Integer, Integer> e : store.cartItems().entrySet()) {
            Model.Product pr = cat.product(e.getKey());
            if (pr == null) continue;
            col.addView(line(pr, e.getValue(), ar));
        }

        col.addView(Ui.spacer(a, 10));
        col.addView(Ui.divider(a));
        col.addView(Ui.spacer(a, 14));

        col.addView(Ui.label(a, Strings.t("checkout"), 15, Ui.TXT, true));
        col.addView(Ui.spacer(a, 10));
        col.addView(field(Strings.t("name"), "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME, false, true, 60));
        col.addView(field(Strings.t("phone"), "", InputType.TYPE_CLASS_PHONE, false, false, 20));
        col.addView(field(Strings.t("address"), "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, true, false, 200));
        col.addView(field(Strings.t("notes"), "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, true, false, 300));

        TextView send = Ui.label(a, Strings.t("send_wa"), 14, Ui.BG, true);
        send.setGravity(Gravity.CENTER);
        send.setBackground(Ui.ripple(a, Ui.round(Ui.GOLD, 14, a)));
        send.setClickable(true);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(a, 52));
        slp.topMargin = Ui.dp(a, 16);
        send.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { send(); }
        });
        col.addView(send, slp);

        TextView note = Ui.text(a, Strings.t("send_note"), 10.5f, Ui.MUTED);
        note.setGravity(Gravity.CENTER);
        note.setLineSpacing(Ui.dp(a, 2), 1f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(a, 10);
        col.addView(note, nlp);

        wrap.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    private View line(final Model.Product pr, final int qty, boolean ar) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.roundStroke(Ui.SURF, 14, Ui.LINE, 1, a));
        int p = Ui.dp(a, 9);
        row.setPadding(p, p, p, p);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = Ui.dp(a, 8);

        FrameLayout thumb = new FrameLayout(a);
        thumb.setBackground(Ui.round(Color.WHITE, 10, a));
        ImageView iv = new ImageView(a);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int ip = Ui.dp(a, 5);
        iv.setPadding(ip, ip, ip, ip);
        thumb.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (TextUtils.isEmpty(pr.img)) {
            thumb.setBackground(Ui.round(Ui.SURF2, 10, a));
            thumb.addView(Ui.wordmark(a, 10), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER));
        } else {
            Img.load(iv, pr, Ui.dp(a, 52), Ui.dp(a, 52), android.R.color.transparent);
        }
        row.addView(thumb, new LinearLayout.LayoutParams(Ui.dp(a, 52), Ui.dp(a, 52)));
        row.addView(Ui.hspacer(a, 10));

        LinearLayout mid = new LinearLayout(a);
        mid.setOrientation(LinearLayout.VERTICAL);
        TextView name = Ui.label(a, pr.name(ar), 12, Ui.TXT, false);
        name.setMaxLines(2);
        name.setEllipsize(TextUtils.TruncateAt.END);
        mid.addView(name);

        String sizeName = pr.sizeName(Store.get(a).sizeOf(pr.id), ar);
        if (!sizeName.isEmpty()) {
            TextView sz = Ui.text(a, Strings.t("sizes") + ": " + sizeName, 10.5f, Ui.MUTED);
            LinearLayout.LayoutParams szlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            szlp.topMargin = Ui.dp(a, 3);
            mid.addView(sz, szlp);
        }

        LinearLayout step = new LinearLayout(a);
        step.setOrientation(LinearLayout.HORIZONTAL);
        step.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = Ui.dp(a, 6);
        step.setBackground(Ui.roundStroke(Ui.SURF2, 10, Ui.LINE, 1, a));
        final TextView qv = Ui.label(a, String.valueOf(qty), 12, Ui.TXT, true);
        qv.setGravity(Gravity.CENTER);
        ImageView minus = Ui.icon(a, R.drawable.ic_minus, Ui.GOLD, 13);
        ImageView plus = Ui.icon(a, R.drawable.ic_plus, Ui.GOLD, 13);
        minus.setPadding(Ui.dp(a, 7), Ui.dp(a, 7), Ui.dp(a, 7), Ui.dp(a, 7));
        plus.setPadding(Ui.dp(a, 7), Ui.dp(a, 7), Ui.dp(a, 7), Ui.dp(a, 7));
        step.addView(minus, new LinearLayout.LayoutParams(Ui.dp(a, 27), Ui.dp(a, 27)));
        step.addView(qv, new LinearLayout.LayoutParams(Ui.dp(a, 30), Ui.dp(a, 27)));
        step.addView(plus, new LinearLayout.LayoutParams(Ui.dp(a, 27), Ui.dp(a, 27)));
        minus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int n = Store.get(a).qtyOf(pr.id) - 1;
                Store.get(a).setQty(pr.id, Math.max(0, n));
                a.rebuild();
            }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Store.get(a).setQty(pr.id, Store.get(a).qtyOf(pr.id) + 1);
                a.rebuild();
            }
        });
        mid.addView(step, stlp);
        row.addView(mid, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView del = Ui.icon(a, R.drawable.ic_close, Ui.MUTED, 15);
        del.setPadding(Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8));
        del.setBackground(Ui.ripple(a, Ui.round(Color.TRANSPARENT, 18, a)));
        del.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Store.get(a).remove(pr.id);
                a.rebuild();
            }
        });
        row.addView(del, new LinearLayout.LayoutParams(Ui.dp(a, 32), Ui.dp(a, 32)));
        row.setLayoutParams(rlp);
        return row;
    }

    private View field(String label, String hint, int type, boolean multiline, boolean isName, int maxLen) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.bottomMargin = Ui.dp(a, 11);

        TextView lb = Ui.label(a, label, 11, Ui.MUTED, false);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.bottomMargin = Ui.dp(a, 5);
        box.addView(lb, llp);

        EditText et = new EditText(a);
        et.setHint(hint);
        et.setHintTextColor(Ui.MUTED);
        et.setTextColor(Ui.TXT);
        et.setTextSize(13);
        et.setTypeface(Ui.SANS);
        et.setInputType(type);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLen)});
        et.setBackground(Ui.roundStroke(Ui.SURF2, 12, Ui.LINE, 1, a));
        int p = Ui.dp(a, 12);
        et.setPadding(p, p, p, p);
        et.setMinHeight(Ui.dp(a, 46));
        if (multiline) {
            et.setMaxLines(3);
            et.setGravity(Gravity.TOP);
        } else {
            et.setSingleLine(true);
        }
        if (isName) nameIn = et;
        else if (type == InputType.TYPE_CLASS_PHONE) phoneIn = et;
        else if (addrIn == null) addrIn = et;
        else notesIn = et;
        box.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    /**
     * Everything the form sends is cleaned and bounded here, whatever the keyboard or the
     * clipboard put in: control characters and line breaks are dropped, runs of spaces collapse,
     * and each field is capped at the same length the EditText enforces.
     */
    private static String clean(EditText et, int max) {
        if (et == null) return "";
        String s = et.getText().toString();
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length() && b.length() < max; i++) {
            char ch = s.charAt(i);
            if (ch == '\n' || ch == '\r' || ch == '\t') {
                if (b.length() > 0 && b.charAt(b.length() - 1) != ' ') b.append(' ');
                continue;
            }
            if (ch < 0x20 || ch == 0x7f) continue;
            b.append(ch);
        }
        return b.toString().trim().replaceAll(" {2,}", " ");
    }

    private void send() {
        boolean ar = Store.get(a).isArabic();
        Store store = Store.get(a);
        String name = clean(nameIn, 60);
        String phone = clean(phoneIn, 20);
        String addr = clean(addrIn, 200);
        String notes = clean(notesIn, 300);
        if (name.length() < 2) { a.toast(Strings.t("err_name")); return; }
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.startsWith("00")) digits = digits.substring(2);
        if (digits.length() < 10 || digits.length() > 15) { a.toast(Strings.t("err_phone")); return; }
        if (addr.length() < 5) { a.toast(Strings.t("err_address")); return; }
        if (store.cartLines() == 0) { a.toast(Strings.t("err_cart")); return; }

        StringBuilder sb = new StringBuilder();
        sb.append(Strings.t("order_subject")).append("\n\n");
        int i = 1;
        for (Map.Entry<Integer, Integer> e : store.cartItems().entrySet()) {
            Model.Product pr = cat.product(e.getKey());
            if (pr == null) continue;
            int idx = store.sizeOf(e.getKey());
            String sz = pr.sizeName(idx, ar);
            sb.append(i++).append(") ").append(pr.name(ar));
            if (!sz.isEmpty()) sb.append(" — ").append(sz);
            sb.append(" — ").append(e.getValue()).append(" ").append(pr.unitFor(e.getValue(), ar));
            int unit = pr.priceFor(idx);
            if (unit > 0) sb.append(" — ").append(unit).append(" ").append(Strings.t("egp"));
            sb.append("\n");
        }
        sb.append("\n");
        sb.append(Strings.t("order_name")).append(": ").append(name).append("\n");
        sb.append(Strings.t("order_phone")).append(": ").append(phone).append("\n");
        if (!addr.isEmpty()) sb.append(Strings.t("order_address")).append(": ").append(addr).append("\n");
        if (!notes.isEmpty()) sb.append(Strings.t("order_notes")).append(": ").append(notes).append("\n");
        a.sendWhatsApp(sb.toString());
    }
}
