package com.yaqeen.trade;

import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The customer side of the chat: start a thread with a name and a phone, ask a question, read the
 * answer. A message that cannot be delivered is kept and sent by itself when the network returns,
 * so the screen never dead-ends.
 */
public final class ChatScreen {

    private final MainActivity a;
    private final ChatStore cs;

    private LinearLayout feed;
    private ScrollView scroll;
    private EditText input;
    private TextView status;
    private boolean busy;

    public ChatScreen(MainActivity a) { this.a = a; this.cs = new ChatStore(a); }

    public View build() {
        final boolean ar = Store.get(a).isArabic();
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackgroundColor(Ui.BG);
        int p = Ui.dp(a, 14);
        col.setPadding(p, p, p, p);

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = Ui.label(a, "\u2039", 26, Ui.GOLD, true);
        back.setPadding(Ui.dp(a, 2), 0, Ui.dp(a, 12), 0);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.back(); }
        });
        head.addView(back);
        LinearLayout titles = new LinearLayout(a);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.label(a, Strings.t("chat_title"), 17, Ui.TXT, true));
        status = Ui.text(a, "", 11, Ui.MUTED);
        titles.addView(status);
        head.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView adm = Ui.text(a, Strings.t("admin_link"), 11, Ui.MUTED);
        adm.setPadding(Ui.dp(a, 6), Ui.dp(a, 6), Ui.dp(a, 6), Ui.dp(a, 6));
        adm.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.showAdmin(); }
        });
        head.addView(adm);

        TextView info = Ui.text(a, Strings.t("contact_info"), 11, Ui.MUTED);
        info.setPadding(Ui.dp(a, 8), Ui.dp(a, 6), Ui.dp(a, 2), Ui.dp(a, 6));
        info.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.showContactInfo(); }
        });
        head.addView(info);
        col.addView(head);

        if (cs.threadId() == null) buildStart(col, ar);
        else buildChat(col, ar);
        return col;
    }

    // ------------------------------------------------------------------ start

    private void buildStart(LinearLayout col, boolean ar) {
        col.addView(Ui.spacer(a, 16));
        TextView intro = Ui.text(a, Strings.t("chat_intro"), 13, Ui.TXT2);
        intro.setLineSpacing(Ui.dp(a, 4), 1f);
        col.addView(intro);
        col.addView(Ui.spacer(a, 16));

        final EditText name = field(Strings.t("chat_name"), false);
        final EditText phone = field(Strings.t("chat_phone"), true);
        name.setText(cs.name());
        phone.setText(cs.phone());
        col.addView(name);
        col.addView(Ui.spacer(a, 10));
        col.addView(phone);
        col.addView(Ui.spacer(a, 16));

        final TextView btn = startButton(Strings.t("chat_start"));
        col.addView(btn);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String n = name.getText().toString().trim();
                final String ph = digits(phone.getText().toString());
                if (n.length() < 2) { toast(Strings.t("chat_bad_name")); return; }
                if (ph.length() < 10 || ph.length() > 15) { toast(Strings.t("chat_bad_phone")); return; }
                btn.setEnabled(false);
                btn.setText(Strings.t("chat_wait"));
                hideKeyboard();
                bg(new Runnable() {
                    @Override public void run() {
                        final ChatApi.Reply r = ChatApi.createThread(ph, n);
                        final Map<String, Object> o = r.json();
                        final String id = ChatApi.field(o, "threadId", null);
                        final String tok = ChatApi.field(o, "token", null);
                        ui(new Runnable() {
                            @Override public void run() {
                                if (id != null && tok != null) {
                                    cs.saveThread(id, tok, n, ph);
                                    a.rebuild();
                                } else {
                                    btn.setEnabled(true);
                                    btn.setText(Strings.t("chat_start"));
                                    toast(Strings.t("chat_offline"));
                                }
                            }
                        });
                    }
                });
            }
        });
    }

    private EditText field(String hint, boolean numeric) {
        EditText e = new EditText(a);
        e.setHint(hint);
        e.setTextSize(14);
        e.setTextColor(Ui.TXT);
        e.setHintTextColor(Ui.MUTED);
        e.setBackground(Ui.roundStroke(Ui.SURF, 12, Ui.LINE, 1, a));
        e.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
        if (numeric) e.setInputType(InputType.TYPE_CLASS_PHONE);
        return e;
    }

    private TextView startButton(String label) {
        TextView b = Ui.label(a, label, 14, 0xFF10131C, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(Ui.dp(a, 16), Ui.dp(a, 13), Ui.dp(a, 16), Ui.dp(a, 13));
        b.setBackground(Ui.ripple(a, Ui.round(Ui.GOLD, 14, a)));
        return b;
    }

    // ------------------------------------------------------------------- chat

    private void buildChat(LinearLayout col, boolean ar) {
        scroll = new ScrollView(a);
        scroll.setVerticalScrollBarEnabled(false);
        feed = new LinearLayout(a);
        feed.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(feed, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        input = field(Strings.t("chat_hint"), false);
        input.setSingleLine(false);
        input.setMaxLines(4);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        row.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView send = startButton(Strings.t("chat_send"));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMarginStart(Ui.dp(a, 8));
        row.addView(send, slp);
        col.addView(Ui.spacer(a, 10));
        col.addView(row);

        send.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sendTyped(); }
        });

        render();
        flush();
        refresh();
    }

    private void sendTyped() {
        if (input == null || busy) return;
        String text = input.getText().toString().trim();
        if (text.length() == 0) return;
        input.setText("");
        hideKeyboard();
        cs.queue(text);
        render();
        flush();
    }

    /** Sends everything waiting, in order. Stops at the first failure so order is kept. */
    private void flush() {
        final List<String> q = cs.pending();
        if (q.isEmpty() || cs.threadId() == null || busy) { render(); return; }
        busy = true;
        bg(new Runnable() {
            @Override public void run() {
                List<String> left = new ArrayList<String>(q);
                boolean failed = false;
                for (String body : q) {
                    ChatApi.Reply r = ChatApi.sendMessage(cs.threadId(), cs.token(), body);
                    if (r.ok()) {
                        left.remove(body);
                        cs.setQueue(new ArrayList<String>(left));
                    } else {
                        failed = true;
                        break;
                    }
                }
                final boolean f = failed;
                busy = false;
                ui(new Runnable() {
                    @Override public void run() {
                        if (f) setStatus(Strings.t("chat_offline"));
                        else setStatus("");
                        render();
                        if (!f) refresh();
                    }
                });
            }
        });
    }

    private void refresh() {
        if (cs.threadId() == null) return;
        bg(new Runnable() {
            @Override public void run() {
                final ChatApi.Reply r = ChatApi.messages(cs.threadId(), cs.token());
                ui(new Runnable() {
                    @Override public void run() {
                        if (r.ok()) {
                            cs.cacheMessages(r.body);
                            setStatus("");
                        } else if (r.status == 401) {
                            // the server forgot this thread: start clean rather than showing an error forever
                            cs.clearThread();
                            a.rebuild();
                            return;
                        } else {
                            setStatus(Strings.t("chat_offline"));
                        }
                        render();
                    }
                });
            }
        });
    }

    private void render() {
        if (feed == null) return;
        feed.removeAllViews();
        List<Object> list = cs.cachedMessages();
        if (list.isEmpty() && cs.pending().isEmpty()) {
            TextView empty = Ui.text(a, Strings.t("chat_empty"), 12, Ui.MUTED);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(a, 24), 0, Ui.dp(a, 24));
            feed.addView(empty);
        }
        for (Object o : list) {
            Map<String, Object> m = Json.obj(o);
            if (m == null) continue;
            addBubble(ChatStore.body(m), "customer".equals(ChatStore.author(m)), false);
        }
        for (String pending : cs.pending()) addBubble(pending, true, true);
        if (scroll != null) {
            scroll.post(new Runnable() {
                @Override public void run() { scroll.fullScroll(View.FOCUS_DOWN); }
            });
        }
    }

    private void addBubble(String text, boolean mine, boolean sending) {
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(mine ? Gravity.END : Gravity.START);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = Ui.dp(a, 6);

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Ui.dp(a, 12), Ui.dp(a, 9), Ui.dp(a, 12), Ui.dp(a, 9));
        box.setBackground(Ui.round(mine ? Ui.SURF2 : Ui.SURF, 14, a));

        TextView body = Ui.text(a, text, 13, mine ? Ui.TXT : Ui.TXT2);
        body.setLineSpacing(Ui.dp(a, 3), 1f);
        box.addView(body);
        if (sending) {
            TextView st = Ui.text(a, Strings.t("chat_sending"), 10, Ui.MUTED);
            st.setPadding(0, Ui.dp(a, 3), 0, 0);
            box.addView(st);
        }

        int max = (int) (a.getResources().getDisplayMetrics().widthPixels * 0.78f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.width = max;
        wrap.addView(box, blp);
        feed.addView(wrap, wlp);
    }

    // ------------------------------------------------------------------ utils

    private void setStatus(String s) { if (status != null) status.setText(s); }

    private void toast(String s) { a.toast(s); }

    private void hideKeyboard() {
        if (input == null) return;
        InputMethodManager im = (InputMethodManager) a.getSystemService(MainActivity.INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    private void bg(Runnable r) { new Thread(r).start(); }

    private void ui(Runnable r) { a.runOnUiThread(r); }

    private static String digits(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') b.append(c);
            else if (c >= '\u0660' && c <= '\u0669') b.append((char) ('0' + (c - '\u0660')));
        }
        return b.toString();
    }
}
