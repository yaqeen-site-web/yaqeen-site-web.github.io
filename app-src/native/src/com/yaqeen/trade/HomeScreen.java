package com.yaqeen.trade;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

/** Home tab: brand hero, category chips, then the native two-column product grid. */
public final class HomeScreen {
    private final MainActivity a;
    private final Model cat;
    private GridAdapter adapter;
    private LinearLayout chips;
    private TextView title;
    private static String selected = "";

    public HomeScreen(MainActivity a) {
        this.a = a;
        this.cat = Catalog.get(a);
    }

    public View build() {
        boolean ar = Store.get(a).isArabic();
        String q = a.query().trim();

        ListView lv = new ListView(a);
        lv.setDivider(null);
        lv.setDividerHeight(0);
        lv.setBackgroundColor(Ui.BG);
        lv.setVerticalScrollBarEnabled(false);
        int p = Ui.dp(a, 12);
        lv.setClipToPadding(false);
        lv.setPadding(p, p, p, p);

        LinearLayout header = new LinearLayout(a);
        header.setOrientation(LinearLayout.VERTICAL);

        if (q.isEmpty()) {
            header.addView(hero(ar));
            header.addView(Ui.spacer(a, 14));
            header.addView(chipStrip(ar));
            header.addView(Ui.spacer(a, 12));
        }

        title = Ui.label(a, "", 14, Ui.TXT, true);
        header.addView(title);
        header.addView(Ui.spacer(a, 9));

        lv.addHeaderView(header, null, false);
        adapter = new GridAdapter(a);
        lv.setAdapter(adapter);
        refresh();

        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG);
        wrap.addView(lv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    private View hero(boolean ar) {
        FrameLayout card = new FrameLayout(a);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF0F2044, 0xFF060A14});
        bg.setCornerRadius(Ui.dp(a, 20));
        bg.setStroke(Math.max(1, Ui.dp(a, 1)), Ui.LINE);
        card.setBackground(bg);
        card.setClipToOutline(true);

        // the site's hero motion sits behind the content and never takes a click
        final HeroView motion = new HeroView(a);
        card.addView(motion, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        card.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                int act = e.getActionMasked();
                if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) motion.release();
                else motion.touch(e.getX(), e.getY());
                return false;
            }
        });

        LinearLayout content = new LinearLayout(a);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int ph = Ui.dp(a, 18), pv = Ui.dp(a, 30);
        content.setPadding(ph, pv, ph, pv);

        LinearLayout mark = new LinearLayout(a);
        mark.setOrientation(LinearLayout.HORIZONTAL);
        mark.setGravity(Gravity.CENTER);
        TextView d1 = Ui.text(a, "\u25c6", 9, Ui.GOLD_D);
        TextView d2 = Ui.text(a, "\u25c6", 9, Ui.GOLD_D);
        final TextView word = Ui.shimmerWordmark(a, 27);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.setMarginStart(Ui.dp(a, 10));
        wlp.setMarginEnd(Ui.dp(a, 10));
        mark.addView(d1);
        mark.addView(word, wlp);
        mark.addView(d2);
        content.addView(mark);

        TextView tag = new GoldText(a);
        Theme theme = Theme.get(a);
        tag.setText(theme.tagline.length() > 0 ? theme.tagline : Strings.t("tagline"));
        tag.setTextSize(13.5f);
        tag.setTypeface(Ui.SANS_B);
        tag.setGravity(Gravity.CENTER);
        tag.setLineSpacing(Ui.dp(a, 2), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(a, 12);
        content.addView(tag, tlp);

        TextView tag2 = Ui.label(a, theme.tagline2.length() > 0 ? theme.tagline2 : Strings.t("tagline2"), 12.5f, theme.tag2Color, true);
        tag2.setGravity(Gravity.CENTER);
        tag2.setLineSpacing(Ui.dp(a, 3), 1f);
        LinearLayout.LayoutParams t2lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        t2lp.topMargin = Ui.dp(a, 8);
        content.addView(tag2, t2lp);

        TextView cta = Ui.pill(a, theme.ctaText != null && theme.ctaText.length() > 0
                ? theme.ctaText : Strings.t("hero_cta"), 13, true);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(a, 16);
        clp.gravity = Gravity.CENTER_HORIZONTAL;
        cta.setPadding(Ui.dp(a, 26), Ui.dp(a, 11), Ui.dp(a, 26), Ui.dp(a, 11));
        cta.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.goTab(MainActivity.TAB_CATS); }
        });
        content.addView(cta, clp);

        TextView note = Ui.text(a, theme.noteText != null && theme.noteText.length() > 0
                ? theme.noteText : Strings.t("hero_note"), 10.5f, Ui.MUTED);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(a, 10);
        content.addView(note, nlp);

        // the gold light is placed once the layout is known, so it sits exactly behind the wordmark
        card.post(new Runnable() {
            @Override public void run() {
                if (word.getWidth() <= 0 || card.getWidth() <= 0) return;
                int[] wl = new int[2];
                int[] cl = new int[2];
                word.getLocationInWindow(wl);
                card.getLocationInWindow(cl);
                float cx = (wl[0] - cl[0]) + word.getWidth() / 2f;
                float cy = (wl[1] - cl[1]) + word.getHeight() / 2f;
                Theme th = Theme.get(a);
                motion.setGlowCentre(cx, cy,
                        Math.max(card.getWidth() * th.glowRadius, word.getWidth() * 0.62f));
            }
        });

        // the site's ticker, mirrored: 74dp cards, 12dp gaps, 86dp band, same steady speed
        ProductStrip strip = new ProductStrip(a, cat.products, ar);
        LinearLayout.LayoutParams stripLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(a, 86));
        stripLp.topMargin = Ui.dp(a, 14);
        content.addView(strip, stripLp);

        card.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private View chipStrip(boolean ar) {
        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipToPadding(false);
        chips = new LinearLayout(a);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        hs.addView(chips, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addChip(Strings.t("all"), "");
        for (Model.Category c : cat.categories) addChip(c.name(ar), c.id);
        return hs;
    }

    private void addChip(final String label, final String id) {
        TextView chip = Ui.pill(a, label, 11.5f, false);
        chip.setTag(id);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(Ui.dp(a, 7));
        chip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                selected = id;
                styleChips();
                refresh();
            }
        });
        chips.addView(chip, lp);
        styleChips();
    }

    private void styleChips() {
        if (chips == null) return;
        for (int i = 0; i < chips.getChildCount(); i++) {
            TextView chip = (TextView) chips.getChildAt(i);
            boolean on = String.valueOf(chip.getTag()).equals(selected);
            chip.setTextColor(on ? Ui.BG : Ui.GOLD_L);
            chip.setBackground(on
                    ? Ui.ripple(a, Ui.round(Ui.GOLD, 22, a))
                    : Ui.ripple(a, Ui.roundStroke(0x14D9B45F, 22, Ui.LINE, 1, a)));
        }
    }

    private void refresh() {
        boolean ar = Store.get(a).isArabic();
        String q = a.query().trim();
        List<Model.Product> items;
        String heading;
        if (!q.isEmpty()) {
            items = cat.search(q);
            heading = Strings.t("results") + " (" + items.size() + ")";
        } else if (!selected.isEmpty()) {
            items = cat.byCategory(selected);
            Model.Category c = cat.category(selected);
            heading = (c == null ? "" : c.name(ar)) + " · " + items.size();
        } else {
            items = cat.products;
            heading = Strings.t("products") + " · " + items.size();
        }
        if (title != null) title.setText(heading);
        if (adapter != null) adapter.setItems(items);
    }
}
