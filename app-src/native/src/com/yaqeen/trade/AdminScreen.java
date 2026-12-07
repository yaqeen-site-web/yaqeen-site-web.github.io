package com.yaqeen.trade;

import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;
import java.util.Map;

/**
 * The shop side: sign in with the admin password (plus the 6-digit code when the server has an
 * authenticator set up), see the threads, open one and reply. Nothing here is reachable without
 * the password, and the password is never stored on the phone: only the session token is.
 */
public final class AdminScreen {

    private final MainActivity a;
    private final ChatStore cs;
    private LinearLayout body;
    private TextView status;

    public AdminScreen(MainActivity a) { this.a = a; this.cs = new ChatStore(a); }

    public View build() {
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
        titles.addView(Ui.label(a, Strings.t("admin_title"), 17, Ui.TXT, true));
        status = Ui.text(a, "", 11, Ui.MUTED);
        titles.addView(status);
        head.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (cs.adminToken() != null) {
            TextView out = Ui.text(a, Strings.t("admin_logout"), 11, Ui.MUTED);
            out.setPadding(Ui.dp(a, 6), Ui.dp(a, 6), Ui.dp(a, 2), Ui.dp(a, 6));
            out.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { cs.setAdminToken(null); a.rebuild(); }
            });
            head.addView(out);
        }
        col.addView(head);

        body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (cs.adminToken() == null) buildLogin();
        else if (cs.adminThread() != null) buildThread();
        else buildList();
        return col;
    }

    // ------------------------------------------------------------------ login

    private void buildLogin() {
        body.addView(Ui.spacer(a, 18));
        final EditText pw = new EditText(a);
        pw.setHint(Strings.t("admin_password"));
        pw.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        pw.setTextSize(14);
        pw.setTextColor(Ui.TXT);
        pw.setHintTextColor(Ui.MUTED);
        pw.setBackground(Ui.roundStroke(Ui.SURF, 12, Ui.LINE, 1, a));
        pw.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
        body.addView(pw);

        final EditText code = new EditText(a);
        code.setHint(Strings.t("admin_code"));
        code.setInputType(InputType.TYPE_CLASS_NUMBER);
        code.setTextSize(14);
        code.setTextColor(Ui.TXT);
        code.setHintTextColor(Ui.MUTED);
        code.setBackground(Ui.roundStroke(Ui.SURF, 12, Ui.LINE, 1, a));
        code.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(a, 10);
        body.addView(code, clp);

        TextView btn = Ui.label(a, Strings.t("admin_login"), 14, 0xFF10131C, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Ui.dp(a, 16), Ui.dp(a, 13), Ui.dp(a, 16), Ui.dp(a, 13));
        btn.setBackground(Ui.ripple(a, Ui.round(Ui.GOLD, 14, a)));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(a, 16);
        body.addView(btn, blp);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String p = pw.getText().toString();
                final String c = code.getText().toString().trim();
                if (p.length() < 6) { a.toast(Strings.t("admin_bad")); return; }
                setStatus(Strings.t("chat_wait"));
                new Thread(new Runnable() {
                    @Override public void run() {
                        final ChatApi.Reply r = ChatApi.adminLogin(p, c);
                        final String tok = ChatApi.field(r.json(), "token", null);
                        a.runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (tok != null) { cs.setAdminToken(tok); setStatus(""); a.rebuild(); }
                                else if (r.status == 503) setStatus(Strings.t("admin_off"));
                                else setStatus(Strings.t("admin_bad"));
                            }
                        });
                    }
                }).start();
            }
        });
    }

    // ------------------------------------------------------------------- list

    private void buildList() {
        setStatus(Strings.t("admin_loading"));
        new Thread(new Runnable() {
            @Override public void run() {
                final ChatApi.Reply r = ChatApi.adminThreads(cs.adminToken());
                a.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        body.removeAllViews();
                        if (!r.ok()) { setStatus(r.status == 401 ? Strings.t("admin_expired") : Strings.t("chat_offline"));
                            if (r.status == 401) cs.setAdminToken(null); return; }
                        Map<String, Object> o = r.json();
                        List<Object> threads = o == null ? null : Json.list(o.get("threads"));
                        setStatus("");
                        if (threads == null || threads.isEmpty()) {
                            body.addView(Ui.text(a, Strings.t("admin_empty"), 12, Ui.MUTED));
                            return;
                        }
                        for (Object t : threads) {
                            final Map<String, Object> m = Json.obj(t);
                            if (m == null) continue;
                            final String id = Json.str(m, "id", "");
                            final String name = Json.str(m, "name", "");
                            final String phone = Json.str(m, "phone", "");
                            LinearLayout row = new LinearLayout(a);
                            row.setOrientation(LinearLayout.VERTICAL);
                            row.setPadding(Ui.dp(a, 12), Ui.dp(a, 11), Ui.dp(a, 12), Ui.dp(a, 11));
                            row.setBackground(Ui.ripple(a, Ui.roundStroke(Ui.SURF, 12, Ui.LINE, 1, a)));
                            row.addView(Ui.label(a, name, 14, Ui.TXT, true));
                            row.addView(Ui.text(a, phone, 11, Ui.MUTED));
                            TextView del = Ui.text(a, Strings.t("admin_delete"), 10, Ui.ERR);
                            del.setPadding(0, Ui.dp(a, 4), 0, 0);
                            del.setOnClickListener(new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    new Thread(new Runnable() {
                                        @Override public void run() {
                                            ChatApi.adminDelete(cs.adminToken(), id);
                                            a.runOnUiThread(new Runnable() {
                                                @Override public void run() { a.rebuild(); }
                                            });
                                        }
                                    }).start();
                                }
                            });
                            row.addView(del);
                            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            rlp.topMargin = Ui.dp(a, 8);
                            row.setOnClickListener(new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    cs.setAdminThread(id, name);
                                    a.rebuild();
                                }
                            });
                            body.addView(row, rlp);
                        }
                    }
                });
            }
        }).start();
    }

    // ----------------------------------------------------------------- thread

    private void buildThread() {
        TextView backList = Ui.text(a, Strings.t("admin_back_list"), 11, Ui.GOLD);
        backList.setPadding(0, 0, 0, Ui.dp(a, 8));
        backList.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { cs.setAdminThread(null, null); a.rebuild(); }
        });
        body.addView(backList);
        body.addView(Ui.label(a, cs.adminThreadName(), 14, Ui.GOLD_L, true));
        final LinearLayout feed = new LinearLayout(a);
        feed.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(a, 10);
        body.addView(feed, flp);

        final EditText reply = new EditText(a);
        reply.setHint(Strings.t("admin_reply_hint"));
        reply.setTextSize(14);
        reply.setTextColor(Ui.TXT);
        reply.setHintTextColor(Ui.MUTED);
        reply.setBackground(Ui.roundStroke(Ui.SURF, 12, Ui.LINE, 1, a));
        reply.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(a, 14);
        body.addView(reply, rlp);

        TextView send = Ui.label(a, Strings.t("chat_send"), 14, 0xFF10131C, true);
        send.setGravity(Gravity.CENTER);
        send.setPadding(Ui.dp(a, 16), Ui.dp(a, 13), Ui.dp(a, 16), Ui.dp(a, 13));
        send.setBackground(Ui.ripple(a, Ui.round(Ui.GOLD, 14, a)));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(a, 10);
        body.addView(send, slp);

        send.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String text = reply.getText().toString().trim();
                if (text.length() == 0) return;
                reply.setText("");
                new Thread(new Runnable() {
                    @Override public void run() {
                        final ChatApi.Reply r = ChatApi.adminReply(cs.adminToken(), cs.adminThread(), text);
                        a.runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (!r.ok()) a.toast(Strings.t("chat_offline"));
                                a.rebuild();
                            }
                        });
                    }
                }).start();
            }
        });

        new Thread(new Runnable() {
            @Override public void run() {
                final ChatApi.Reply r = ChatApi.adminMessages(cs.adminToken(), cs.adminThread());
                a.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        feed.removeAllViews();
                        List<Object> list = ChatApi.messageList(r);
                        for (Object o : list) {
                            Map<String, Object> m = Json.obj(o);
                            if (m == null) continue;
                            boolean mine = "admin".equals(Json.str(m, "author", ""));
                            TextView line = Ui.text(a, Json.str(m, "body", ""), 13,
                                    mine ? Ui.GOLD_L : Ui.TXT2);
                            line.setPadding(Ui.dp(a, 10), Ui.dp(a, 7), Ui.dp(a, 10), Ui.dp(a, 7));
                            line.setBackground(Ui.round(mine ? Ui.SURF2 : Ui.SURF, 10, a));
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            lp.topMargin = Ui.dp(a, 6);
                            LinearLayout wrap = new LinearLayout(a);
                            wrap.setGravity(mine ? Gravity.END : Gravity.START);
                            wrap.addView(line);
                            feed.addView(wrap, lp);
                        }
                    }
                });
            }
        }).start();
    }

    private void setStatus(String s) { if (status != null) status.setText(s); }
}
