package com.yaqeen.trade;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Brand colours, type and small view builders shared by every screen. */
public final class Ui {
    public static final int BG      = 0xFF080C16;
    public static final int BG2     = 0xFF0A101C;
    public static final int SURF    = 0xFF0D1426;
    public static final int SURF2   = 0xFF121B31;
    public static final int GOLD    = 0xFFD9B45F;
    public static final int GOLD_L  = 0xFFF3D98B;
    public static final int GOLD_D  = 0xFFC99A3A;
    public static final int TXT     = 0xFFECE6D6;
    public static final int TXT2    = 0xFFB9B3A4;
    public static final int MUTED   = 0xFF8F93A6;
    public static final int LINE    = 0x33D9B45F;
    public static final int WA      = 0xFF25D366;
    public static final int ERR     = 0xFFE57373;

    public static final Typeface SERIF = Typeface.create("serif", Typeface.BOLD);
    public static final Typeface SANS  = Typeface.create("sans-serif", Typeface.NORMAL);
    public static final Typeface SANS_B= Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private Ui() {}

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable round(int color, float radiusDp, Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    public static GradientDrawable roundStroke(int fill, float radiusDp, int stroke, float strokeDp, Context c) {
        GradientDrawable d = round(fill, radiusDp, c);
        d.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        return d;
    }

    public static Drawable ripple(Context c, Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x40D9B45F), content, null);
    }

    public static TextView text(Context c, CharSequence s, float sizeSp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        t.setTypeface(SANS);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static TextView label(Context c, CharSequence s, float sizeSp, int color, boolean bold) {
        TextView t = text(c, s, sizeSp, color);
        t.setTypeface(bold ? SANS_B : SANS);
        return t;
    }

    public static TextView wordmark(Context c, float sizeSp) {
        TextView t = text(c, "YAQEEN", sizeSp, GOLD);
        t.setTypeface(SERIF);
        t.setLetterSpacing(0.16f);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    /** The wordmark with the site's gold shimmer sweep and halo (see ShimmerText). */
    public static TextView shimmerWordmark(Context c, float sizeSp) {
        ShimmerText t = new ShimmerText(c);
        t.setText("YAQEEN");
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTypeface(Typeface.create(SERIF, Typeface.BOLD));
        t.setLetterSpacing(0.15f);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setShadowLayer(0.1f, 0f, 0f, 0x00000000);
        return t;
    }

    /** The wordmark with the site's slow gold halo (see GlowText). */
    public static TextView glowWordmark(Context c, float sizeSp) {
        GlowText t = new GlowText(c);
        t.setText("YAQEEN");
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(GOLD);
        t.setTypeface(Typeface.create(SERIF, Typeface.BOLD));
        t.setLetterSpacing(0.15f);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setShadowLayer(0.1f, 0f, 0f, 0x00000000);
        return t;
    }

    /**
     * The price line, the same rule the website uses: the price when it is set, otherwise
     * "price coming soon", and the old price struck through when there is a discount.
     */
    public static CharSequence priceText(Context c, Model.Product p, int sizeIdx) {
        int v = p.priceFor(sizeIdx), o = p.oldFor(sizeIdx);
        if (v <= 0) return Strings.t("price_soon");
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append(v + " " + Strings.t("egp"));
        if (o > v) {
            int st = sb.length();
            sb.append("  " + o + " " + Strings.t("egp"));
            sb.setSpan(new StrikethroughSpan(), st, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new ForegroundColorSpan(MUTED), st, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sb;
    }

    public static ImageView icon(Context c, int res, int tint, float sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageResource(res);
        v.setColorFilter(tint);
        int s = dp(c, sizeDp);
        v.setLayoutParams(new LinearLayout.LayoutParams(s, s));
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return v;
    }

    public static View spacer(Context c, float hDp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, hDp)));
        return v;
    }

    public static View hspacer(Context c, float wDp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, wDp), 1));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(0x1FD9B45F);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.6f))));
        return v;
    }

    /** Gold outline pill used for chips and small buttons. */
    public static TextView pill(Context c, CharSequence s, float sizeSp, boolean filled) {
        TextView t = text(c, s, sizeSp, filled ? BG : GOLD_L);
        t.setTypeface(SANS_B);
        t.setGravity(Gravity.CENTER);
        int ph = dp(c, 14), pv = dp(c, 8);
        t.setPadding(ph, pv, ph, pv);
        t.setBackground(filled
                ? ripple(c, round(GOLD, 22, c))
                : ripple(c, roundStroke(0x14D9B45F, 22, LINE, 1, c)));
        return t;
    }

    public static int alpha(int color, float a) {
        return Color.argb(Math.round(255 * a), Color.red(color), Color.green(color), Color.blue(color));
    }
}
