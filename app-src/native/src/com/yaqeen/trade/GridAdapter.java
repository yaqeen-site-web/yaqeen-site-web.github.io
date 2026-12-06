package com.yaqeen.trade;

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

/** Two-column product grid built on ListView so rows recycle and scrolling stays smooth. */
public class GridAdapter extends BaseAdapter {
    private final MainActivity a;
    private List<Catalog.Product> items = new ArrayList<>();
    private final int gap;

    public GridAdapter(MainActivity a) {
        this.a = a;
        this.gap = Ui.dp(a, 9);
    }

    public void setItems(List<Catalog.Product> list) {
        items = list == null ? new ArrayList<Catalog.Product>() : list;
        notifyDataSetChanged();
    }

    @Override public int getCount() { return (items.size() + 1) / 2; }

    @Override public Object getItem(int position) { return items.get(position * 2); }

    @Override public long getItemId(int position) { return position; }

    @Override public boolean hasStableIds() { return false; }

    @Override public View getView(int position, View convertView, ViewGroup parent) {
        LinearLayout row;
        if (convertView instanceof LinearLayout) {
            row = (LinearLayout) convertView;
        } else {
            row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 0, 0, gap);
        }
        row.removeAllViews();
        int i = position * 2;
        row.addView(ProductCard.build(a, items.get(i)),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        View spacer = new View(a);
        row.addView(spacer, new LinearLayout.LayoutParams(gap, 1));
        if (i + 1 < items.size()) {
            row.addView(ProductCard.build(a, items.get(i + 1)),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        } else {
            row.addView(new View(a),
                    new LinearLayout.LayoutParams(0, 1, 1f));
        }
        return row;
    }
}
