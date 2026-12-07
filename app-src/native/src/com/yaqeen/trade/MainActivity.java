package com.yaqeen.trade;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;

/**
 * The whole app: one native Activity with a real app bar, four bottom-nav tabs and
 * native screens. Window insets from the status bar, gesture bar and display cutout are
 * applied as padding to the app shell, so nothing is ever drawn under the system bars.
 */
public class MainActivity extends Activity implements Store.Listener {

    public static final int TAB_HOME = 0, TAB_CATS = 1, TAB_CART = 2, TAB_CONTACT = 3;

    private FrameLayout root;
    private FrameLayout content;
    private LinearLayout bottomNav;
    private TextView badge;
    private EditText search;
    private View screen;
    private final View[] navItems = new View[4];
    private final TextView[] navLabels = new TextView[4];
    private final ImageView[] navIcons = new ImageView[4];

    private int tab = TAB_HOME;
    private int openProduct = -1;
    private String openCat = null;
    private String query = "";
    private boolean openContact;
    private boolean openAdmin;

    private static final class NavState {
        int tab; int product; String cat;
        NavState(int t, int p, String c) { tab = t; product = p; cat = c; }
    }
    private final ArrayDeque<NavState> history = new ArrayDeque<>();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Store.get(this).addListener(this);
        Img.init(getAssets(), getCacheDir());

        root = new FrameLayout(this);
        root.setBackgroundColor(Ui.BG);
        setContentView(root);
        applyEdgeToEdge();

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.addView(buildAppBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content = new FrameLayout(this);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        shell.addView(content, clp);

        shell.addView(buildBottomNav(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(shell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        applyLanguage();
        render(false);
        // The bundled catalogue is already on screen; the refresh starts after that.
        root.postDelayed(new Runnable() {
            @Override public void run() { refreshCatalogOnce(); refreshThemeOnce(); }
        }, 600);
    }

    private boolean themeChecked = false;

    /**
     * One theme request per launch. The bundled values are already on screen, so a failure is
     * invisible; when the published theme differs, the screen is redrawn from the new values.
     */
    private void refreshThemeOnce() {
        if (themeChecked) return;
        themeChecked = true;
        new Thread(new Runnable() {
            @Override public void run() {
                Theme.refresh(getApplicationContext(), new Runnable() {
                    @Override public void run() {
                        runOnUiThread(new Runnable() {
                            @Override public void run() { render(false); }
                        });
                    }
                });
            }
        }).start();
    }

    private boolean refreshed = false;

    /** One catalogue request per launch, after the first screen is up. Every failure is silent. */
    private void refreshCatalogOnce() {
        if (refreshed) return;
        refreshed = true;
        final android.content.Context app = getApplicationContext();
        final android.content.SharedPreferences prefs =
                app.getSharedPreferences("yaqeen", MODE_PRIVATE);
        if (System.currentTimeMillis() - prefs.getLong("lastCheck", 0L) < 10 * 60 * 1000L) return;
        new Thread(new Runnable() {
            @Override public void run() {
                String body = Remote.fetch(Remote.CATALOG_URL);
                prefs.edit().putLong("lastCheck", System.currentTimeMillis()).apply();
                if (body == null) return;
                final Model next = Model.mergeIfNewer(Catalog.get(app), body);
                if (next == null) return;
                prefs.edit().putString("catalogJson", body)
                        .putInt("catalogVersion", next.version).apply();
                runOnUiThread(new Runnable() {
                    @Override public void run() { applyCatalog(next); }
                });
            }
        }).start();
    }

    /** Swaps in a newer catalogue without disturbing a form the user is filling in. */
    private void applyCatalog(Model next) {
        Catalog.set(next);
        boolean typing = getCurrentFocus() instanceof EditText;
        boolean listScreen = openProduct < 0 && tab != TAB_CONTACT
                && (tab == TAB_HOME || tab == TAB_CATS || openCat != null);
        if (!typing && listScreen) render(false); else updateNav();
    }

    // ---------------------------------------------------------------- insets

    private void applyEdgeToEdge() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
            w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        }
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int l, t, r, b;
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                            | WindowInsets.Type.displayCutout());
                    l = i.left; t = i.top; r = i.right; b = i.bottom;
                } else {
                    l = insets.getSystemWindowInsetLeft();
                    t = insets.getSystemWindowInsetTop();
                    r = insets.getSystemWindowInsetRight();
                    b = insets.getSystemWindowInsetBottom();
                    if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                        DisplayCutout dc = insets.getDisplayCutout();
                        l = Math.max(l, dc.getSafeInsetLeft());
                        t = Math.max(t, dc.getSafeInsetTop());
                        r = Math.max(r, dc.getSafeInsetRight());
                        b = Math.max(b, dc.getSafeInsetBottom());
                    }
                }
                v.setPadding(l, t, r, b);
                return insets;
            }
        });
        root.requestApplyInsets();
    }

    // ---------------------------------------------------------------- app bar

    private View buildAppBar() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG2);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(Ui.dp(this, 58));
        int ph = Ui.dp(this, 12), pv = Ui.dp(this, 9);
        bar.setPadding(ph, pv, ph, pv);

        TextView logo = Ui.wordmark(this, 19);
        logo.setMaxLines(1);
        bar.addView(logo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bar.addView(Ui.hspacer(this, 10));

        search = new EditText(this);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setHint(Strings.t("search_hint"));
        search.setHintTextColor(Ui.MUTED);
        search.setTextColor(Ui.TXT);
        search.setTextSize(13);
        search.setTypeface(Ui.SANS);
        search.setBackground(Ui.ripple(this, Ui.roundStroke(Ui.SURF2, 20, Ui.LINE, 1, this)));
        int sp = Ui.dp(this, 12), sv = Ui.dp(this, 8);
        search.setPadding(sp, sv, sp, sv);
        search.setMinimumHeight(Ui.dp(this, 40));
        Drawable mag = getResources().getDrawable(R.drawable.ic_search, getTheme()).mutate();
        mag.setTint(Ui.MUTED);
        search.setCompoundDrawablesRelativeWithIntrinsicBounds(mag, null, null, null);
        search.setCompoundDrawablePadding(Ui.dp(this, 7));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable e) {
                query = e.toString();
                if (!query.isEmpty() && (tab != TAB_HOME || openProduct >= 0 || openCat != null)) {
                    history.clear();
                    tab = TAB_HOME; openProduct = -1; openCat = null;
                    render(false);
                } else if (tab == TAB_HOME && openProduct < 0 && openCat == null) {
                    render(false);
                }
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(search, slp);
        bar.addView(Ui.hspacer(this, 8));

        FrameLayout cartBtn = new FrameLayout(this);
        cartBtn.setBackground(Ui.ripple(this, Ui.round(Ui.SURF2, 20, this)));
        ImageView cartIcon = Ui.icon(this, R.drawable.ic_cart, Ui.GOLD, 22);
        FrameLayout.LayoutParams cip = new FrameLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22),
                Gravity.CENTER);
        cartBtn.addView(cartIcon, cip);
        badge = Ui.label(this, "0", 10, Ui.BG, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(Ui.round(Ui.GOLD, 9, this));
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(Ui.dp(this, 18), Ui.dp(this, 18),
                Gravity.TOP | Gravity.END);
        blp.topMargin = Ui.dp(this, 2);
        blp.setMarginEnd(Ui.dp(this, 2));
        cartBtn.addView(badge, blp);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 42));
        cartBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goTab(TAB_CART); }
        });
        bar.addView(cartBtn, clp);

        wrap.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrap.addView(Ui.divider(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.7f))));
        return wrap;
    }

    // ------------------------------------------------------------- bottom nav

    private View buildBottomNav() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Ui.BG2);
        wrap.addView(Ui.divider(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.7f))));

        bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        int[] icons = {R.drawable.ic_home, R.drawable.ic_grid, R.drawable.ic_cart, R.drawable.ic_chat};
        String[] keys = {"tab_home", "tab_cats", "tab_cart", "tab_contact"};
        for (int i = 0; i < 4; i++) {
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(Ui.dp(this, 58));
            int ip = Ui.dp(this, 8), iv = Ui.dp(this, 7);
            item.setPadding(ip, iv, ip, iv);
            item.setBackground(Ui.ripple(this, Ui.round(Color.TRANSPARENT, 14, this)));
            ImageView ic = Ui.icon(this, icons[i], Ui.MUTED, 21);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(this, 21), Ui.dp(this, 21));
            ilp.gravity = Gravity.CENTER_HORIZONTAL;
            item.addView(ic, ilp);
            TextView lb = Ui.label(this, Strings.t(keys[i]), 10.5f, Ui.MUTED, false);
            lb.setGravity(Gravity.CENTER);
            lb.setMaxLines(1);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.gravity = Gravity.CENTER_HORIZONTAL;
            llp.topMargin = Ui.dp(this, 3);
            item.addView(lb, llp);
            final int t = i;
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { goTab(t); }
            });
            navItems[i] = item; navIcons[i] = ic; navLabels[i] = lb;
            bottomNav.addView(item, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        wrap.addView(bottomNav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    private void updateNav() {
        for (int i = 0; i < 4; i++) {
            boolean on = (i == tab) && openProduct < 0 && openCat == null;
            navIcons[i].setColorFilter(on ? Ui.GOLD : Ui.MUTED);
            navLabels[i].setTextColor(on ? Ui.GOLD : Ui.MUTED);
            navLabels[i].setTypeface(on ? Ui.SANS_B : Ui.SANS);
        }
        int n = Store.get(this).cartCount();
        badge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        badge.setText(String.valueOf(n > 99 ? 99 : n));
    }

    // ------------------------------------------------------------- navigation

    public void goTab(int t) {
        if (tab == t && openProduct < 0 && openCat == null) {
            return;
        }
        history.clear();
        tab = t;
        openProduct = -1;
        openCat = null;
        render(true);
    }

    public void openProduct(int id) {
        history.push(new NavState(tab, openProduct, openCat));
        openProduct = id;
        openCat = null;
        render(true);
    }

    public void openCategory(String catId) {
        history.push(new NavState(tab, openProduct, openCat));
        openCat = catId;
        openProduct = -1;
        render(true);
    }

    /** The تواصل tab is the chat; the contact details sit one tap away. */
    public void showAdmin() { openAdmin = true; render(true); }

    public void showContactInfo() { openContact = true; render(true); }

    public void showChat() { openContact = false; tab = TAB_CONTACT; openProduct = -1; openCat = null; render(false); }

    public void back() {
        if (openAdmin) { openAdmin = false; render(false); return; }
        if (openContact) { openContact = false; render(false); return; }
        if (!history.isEmpty()) {
            NavState s = history.pop();
            tab = s.tab; openProduct = s.product; openCat = s.cat;
            render(false);
        } else if (tab != TAB_HOME || openProduct >= 0 || openCat != null) {
            tab = TAB_HOME; openProduct = -1; openCat = null;
            render(false);
        } else {
            super.onBackPressed();
        }
    }

    @Override public void onBackPressed() { back(); }

    public void rebuild() { render(false); }

    private void render(boolean animate) {
        View v;
        boolean slide = false;
        if (openAdmin) {
            v = new AdminScreen(this).build();
            slide = true;
        } else if (openProduct >= 0) {
            v = new ProductScreen(this, openProduct).build();
            slide = true;
        } else if (openCat != null) {
            v = new CatListScreen(this, openCat).build();
            slide = true;
        } else if (tab == TAB_CATS) {
            v = new CategoriesScreen(this).build();
        } else if (tab == TAB_CART) {
            v = new CartScreen(this).build();
        } else if (tab == TAB_CONTACT) {
            v = openContact ? new ContactScreen(this).build() : new ChatScreen(this).build();
        } else {
            v = new HomeScreen(this).build();
        }
        if (screen != null) content.removeView(screen);
        screen = v;
        content.addView(v, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (animate) {
            float dx = slide ? (isRtl() ? -1 : 1) * Ui.dp(this, 36) : 0;
            v.setAlpha(0f);
            v.setTranslationX(dx);
            v.setTranslationY(slide ? 0 : Ui.dp(this, 10));
            v.animate().alpha(1f).translationX(0f).translationY(0f)
                    .setDuration(slide ? 240 : 190)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
        updateNav();
    }

    public boolean isRtl() { return Store.get(this).isArabic(); }

    private void applyLanguage() {
        int dir = isRtl() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
        root.setLayoutDirection(dir);
        search.setHint(Strings.t("search_hint"));
        String[] keys = {"tab_home", "tab_cats", "tab_cart", "tab_contact"};
        for (int i = 0; i < 4; i++) navLabels[i].setText(Strings.t(keys[i]));
        updateNav();
    }

    public void onLanguageChanged() {
        applyLanguage();
        render(false);
    }

    @Override public void onStoreChanged() { updateNav(); }

    @Override protected void onDestroy() {
        Store.get(this).removeListener(this);
        super.onDestroy();
    }

    // ---------------------------------------------------------------- helpers

    public String versionLabel() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
            String when = new java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.US)
                    .format(new java.util.Date(pi.lastUpdateTime));
            return pi.versionName + " (" + code + ") \u00b7 " + when;
        } catch (Exception e) {
            return "";
        }
    }

    public String query() { return query; }

    public void clearSearch() {
        query = "";
        if (search != null) search.setText("");
    }

    public void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    /** Opens WhatsApp with the order text; no INTERNET permission is needed for this. */
    /**
     * Hands the order to WhatsApp as an explicit intent: the package is named, so the text cannot
     * be picked up by any other app that happens to answer a wa.me link. If neither WhatsApp nor
     * WhatsApp Business is installed the order text is NOT sent anywhere else; the user is told
     * the number instead.
     */
    public void sendWhatsApp(String text) {
        String num = Catalog.get(this).whatsapp;
        String encoded = Uri.encode(text);
        String[] targets = {"com.whatsapp", "com.whatsapp.w4b"};
        for (String pkg : targets) {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/" + num + "?text=" + encoded));
                i.setPackage(pkg);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return;
            } catch (Throwable ignored) {
                // try the next WhatsApp package
            }
        }
        toast(Strings.t("wa_fallback"));
    }
}
