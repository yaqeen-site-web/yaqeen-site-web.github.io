package com.yaqeen.trade;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** Sections tab: the seven sections as native cards. */
public final class CategoriesScreen {
    private final MainActivity a;
    private final Catalog cat;

    public CategoriesScreen(MainActivity a) {
        this.a = a;
        this.cat = Catalog.get(a);
    }

    public View build() {
        boolean ar = Store.get(a).isArabic();
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG);
        int p = Ui.dp(a, 14);
        wrap.setPadding(p, p, p, 0);

        wrap.addView(Ui.label(a, Strings.t("sections_title"), 18, Ui.TXT, true));
        TextView sub = Ui.text(a, Strings.t("sections_sub"), 12, Ui.MUTED);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(a, 5);
        slp.bottomMargin = Ui.dp(a, 14);
        wrap.addView(sub, slp);

        ListView lv = new ListView(a);
        lv.setDivider(null);
        lv.setDividerHeight(0);
        lv.setBackgroundColor(Ui.BG);
        lv.setVerticalScrollBarEnabled(false);
        lv.setClipToPadding(false);
        lv.setPadding(0, 0, 0, p);
        lv.setAdapter(new CatAdapter(ar));
        wrap.addView(lv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    private final class CatAdapter extends BaseAdapter {
        private final boolean ar;
        private final int gap = Ui.dp(a, 10);
        CatAdapter(boolean ar) { this.ar = ar; }

        @Override public int getCount() { return (cat.categories.size() + 1) / 2; }
        @Override public Object getItem(int i) { return cat.categories.get(i * 2); }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            if (convertView instanceof LinearLayout) row = (LinearLayout) convertView;
            else {
                row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 0, 0, gap);
            }
            row.removeAllViews();
            int i = position * 2;
            row.addView(card(cat.categories.get(i)),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(new View(a), new LinearLayout.LayoutParams(gap, 1));
            if (i + 1 < cat.categories.size()) {
                row.addView(card(cat.categories.get(i + 1)),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            } else {
                row.addView(new View(a), new LinearLayout.LayoutParams(0, 1, 1f));
            }
            return row;
        }

        private View card(final Catalog.Category c) {
            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setBackground(Ui.roundStroke(Ui.SURF, 16, Ui.LINE, 1, a));
            card.setClickable(true);
            card.setForeground(Ui.ripple(a, Ui.round(android.graphics.Color.TRANSPARENT, 16, a)));
            int ph = Ui.dp(a, 10), pv = Ui.dp(a, 16);
            card.setPadding(ph, pv, ph, pv);

            LinearLayout badge = new LinearLayout(a);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(Ui.round(0x1FD9B45F, 24, a));
            int bs = Ui.dp(a, 46);
            badge.addView(Ui.icon(a, iconFor(c.id), Ui.GOLD, 23),
                    new LinearLayout.LayoutParams(Ui.dp(a, 23), Ui.dp(a, 23)));
            card.addView(badge, new LinearLayout.LayoutParams(bs, bs));

            TextView name = Ui.label(a, c.name(ar), 12.5f, Ui.TXT, true);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(a, 10);
            card.addView(name, nlp);

            TextView count = Ui.text(a, cat.countIn(c.id) + " " + Strings.t("items_count"), 10, Ui.MUTED);
            count.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = Ui.dp(a, 4);
            card.addView(count, clp);

            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { a.openCategory(c.id); }
            });
            return card;
        }
    }

    static int iconFor(String catId) {
        switch (catId) {
            case "c1": return R.drawable.ic_cable;
            case "c2": return R.drawable.ic_charger;
            case "c3": return R.drawable.ic_headphones;
            case "c4": return R.drawable.ic_battery;
            case "c5": return R.drawable.ic_wireless;
            case "c6": return R.drawable.ic_accessory;
            default: return R.drawable.ic_parts;
        }
    }
}
