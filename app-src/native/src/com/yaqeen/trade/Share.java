package com.yaqeen.trade;

/**
 * One product, written the way the quote tool reads it: "1) name × qty unit".
 * Used by the share action on a product, so the shop can paste the message straight into
 * quote.html and get the item and quantity back without retyping anything.
 */
public final class Share {

    private Share() {}

    public static String itemText(MainActivity a, Model.Product p, int qty, String size) {
        boolean ar = Store.get(a).isArabic();
        int n = Math.max(1, qty);
        StringBuilder sb = new StringBuilder();
        sb.append(Strings.t("share_head")).append("\n\n");
        sb.append(Strings.t("share_items")).append("\n");
        sb.append("1) ").append(p.name(ar));
        if (size != null && !size.isEmpty()) sb.append(" — ").append(size);
        sb.append(" × ").append(n).append(" ").append(p.unitFor(n, ar)).append("\n\n");
        sb.append(Strings.t("share_ref")).append(" ").append(p.id)
                .append(" — yaqeen-site-web.github.io");
        return sb.toString();
    }

    public static void send(MainActivity a, Model.Product p, int qty, String size) {
        if (p == null) return;
        a.sendWhatsApp(itemText(a, p, qty, size));
    }
}
