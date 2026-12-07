package com.yaqeen.trade;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The chat's own little state: who this customer is, the thread token, and messages waiting for a network. */
public final class ChatStore {

    private final SharedPreferences p;

    public ChatStore(Context c) {
        p = c.getSharedPreferences("yaqeen_chat", Context.MODE_PRIVATE);
    }

    public String threadId() { return p.getString("threadId", null); }

    /** Which thread the admin has open. Kept here because the screen is rebuilt on every tap. */
    public String adminThread() { return p.getString("adminThread", null); }

    public String adminThreadName() { return p.getString("adminThreadName", ""); }

    public void setAdminThread(String id, String name) {
        if (id == null) p.edit().remove("adminThread").remove("adminThreadName").apply();
        else p.edit().putString("adminThread", id).putString("adminThreadName", name).apply();
    }

    /** Only the admin session token is kept, never the password. */
    public String adminToken() { return p.getString("adminToken", null); }

    public void setAdminToken(String t) {
        if (t == null) p.edit().remove("adminToken").remove("adminThread").remove("adminThreadName").apply();
        else p.edit().putString("adminToken", t).apply();
    }
    public String token() { return p.getString("token", null); }
    public String name() { return p.getString("name", ""); }
    public String phone() { return p.getString("phone", ""); }

    public void saveThread(String id, String tok, String name, String phone) {
        p.edit().putString("threadId", id).putString("token", tok)
                .putString("name", name).putString("phone", phone).apply();
    }

    public void clearThread() {
        p.edit().remove("threadId").remove("token").remove("queue").apply();
    }

    /** A message the app could not deliver yet. Kept in order, sent as soon as the network allows. */
    public void queue(String body) {
        List<String> q = pending();
        q.add(body);
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < q.size(); i++) {
            if (i > 0) b.append(',');
            b.append('"').append(ChatApi.esc(q.get(i))).append('"');
        }
        p.edit().putString("queue", b.append(']').toString()).apply();
    }

    public List<String> pending() {
        List<String> out = new ArrayList<String>();
        String raw = p.getString("queue", "[]");
        try {
            List<Object> l = Json.list(Json.parse(raw));
            if (l != null) for (Object o : l) if (o instanceof String) out.add((String) o);
        } catch (Throwable t) {
            // a corrupted queue is not worth crashing over
        }
        return out;
    }

    public void setQueue(List<String> q) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < q.size(); i++) {
            if (i > 0) b.append(',');
            b.append('"').append(ChatApi.esc(q.get(i))).append('"');
        }
        p.edit().putString("queue", b.append(']').toString()).apply();
    }

    public boolean hasPending() { return !pending().isEmpty(); }

    /** Local copy of the thread so it can be shown without a network. */
    public void cacheMessages(String json) { p.edit().putString("cache", json == null ? "{}" : json).apply(); }

    /** The last /messages body the server sent, so the thread still shows with no network. */
    public List<Object> cachedMessages() {
        List<Object> out = new ArrayList<Object>();
        try {
            Map<String, Object> o = Json.obj(Json.parse(p.getString("cache", "{}")));
            List<Object> l = o == null ? null : Json.list(o.get("messages"));
            if (l != null) out.addAll(l);
        } catch (Throwable t) {
            // a missing or corrupted cache just means an empty thread
        }
        return out;
    }

    public static String author(Map<String, Object> m) { return Json.str(m, "author", ""); }
    public static String body(Map<String, Object> m) { return Json.str(m, "body", ""); }
}
