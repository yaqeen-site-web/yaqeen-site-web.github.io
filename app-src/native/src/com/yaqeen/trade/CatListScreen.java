package com.yaqeen.trade;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

/** One section opened: its products in the native grid. */
public final class CatListScreen {
    private final MainActivity a;
    private final String catId;

    public CatListScreen(MainActivity a, String catId) {
        this.a = a;
        this.catId = catId;
    }

    public View build() {
        boolean ar = Store.get(a).isArabic();
        Catalog cat = Catalog.get(a);
        Catalog.Category c = cat.category(catId);
        List<Catalog.Product> items = cat.byCategory(catId);

        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG);

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        int hp = Ui.dp(a, 12);
        head.setPadding(hp, Ui.dp(a, 10), hp, Ui.dp(a, 6));

        ImageView back = Ui.icon(a, R.drawable.ic_back, Ui.GOLD, 20);
        back.setBackground(Ui.ripple(a, Ui.round(Ui.SURF2, 20, a)));
        int bp = Ui.dp(a, 9);
        back.setPadding(bp, bp, bp, bp);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.back(); }
        });
        head.addView(back, new LinearLayout.LayoutParams(Ui.dp(a, 38), Ui.dp(a, 38)));
        head.addView(Ui.hspacer(a, 10));

        LinearLayout titles = new LinearLayout(a);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.label(a, c == null ? "" : c.name(ar), 16, Ui.TXT, true));
        TextView cnt = Ui.text(a, items.size() + " " + Strings.t("items_count"), 11, Ui.MUTED);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(a, 3);
        titles.addView(cnt, clp);
        head.addView(titles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView badge = Ui.icon(a, CategoriesScreen.iconFor(catId), Ui.GOLD, 22);
        head.addView(badge, new LinearLayout.LayoutParams(Ui.dp(a, 22), Ui.dp(a, 22)));
        wrap.addView(head);

        ListView lv = new ListView(a);
        lv.setDivider(null);
        lv.setDividerHeight(0);
        lv.setBackgroundColor(Ui.BG);
        lv.setVerticalScrollBarEnabled(false);
        int p = Ui.dp(a, 12);
        lv.setClipToPadding(false);
        lv.setPadding(p, Ui.dp(a, 6), p, p);
        GridAdapter adapter = new GridAdapter(a);
        adapter.setItems(items);
        lv.setAdapter(adapter);
        wrap.addView(lv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }
}
