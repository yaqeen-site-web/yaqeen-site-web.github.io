package com.yaqeen.trade;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

/**
 * The chat client: everything the app says to the Yaqeen server.
 *
 * Deliberately plain Java (HttpURLConnection + the app's own Json parser) so the exact code the
 * screens run can also be executed and checked outside Android.
 */
public final class ChatApi {

    public static final String BASE = "https://yaqeen-production.up.railway.app";

    private static final int CONNECT_MS = 6000;
    private static final int READ_MS = 12000;

    private ChatApi() {}

    /** status 0 means the request never reached the server (no network, timeout). */
    public static final class Reply {
        public final int status;
        public final String body;
        Reply(int status, String body) { this.status = status; this.body = body; }
        public boolean ok() { return status >= 200 && status < 300; }
        public Map<String, Object> json() {
            if (body == null) return null;
            try { return Json.obj(Json.parse(body)); } catch (Throwable t) { return null; }
        }
    }

    private static Reply call(String method, String path, String json, String bearer) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(BASE + path).openConnection();
            c.setRequestMethod(method);
            c.setConnectTimeout(CONNECT_MS);
            c.setReadTimeout(READ_MS);
            c.setUseCaches(false);
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("User-Agent", "Yaqeen-Android");
            if (bearer != null) c.setRequestProperty("Authorization", "Bearer " + bearer);
            if (json != null) {
                byte[] out = json.getBytes("UTF-8");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setFixedLengthStreamingMode(out.length);
                OutputStream os = c.getOutputStream();
                os.write(out);
                os.flush();
                os.close();
            }
            int status = c.getResponseCode();
            InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
            String body = "";
            if (in != null) {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                in.close();
                body = new String(bo.toByteArray(), "UTF-8");
            }
            return new Reply(status, body);
        } catch (Throwable t) {
            return new Reply(0, null);
        } finally {
            if (c != null) c.disconnect();
        }
    }

    static String esc(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch));
                    else b.append(ch);
            }
        }
        return b.toString();
    }

    public static Reply health() { return call("GET", "/health", null, null); }

    /** Opens (or reopens) the thread for this phone. Returns {threadId, token, name} or null. */
    public static Reply createThread(String phone, String name) {
        String body = "{\"phone\":\"" + esc(phone) + "\",\"name\":\"" + esc(name) + "\"}";
        return call("POST", "/threads", body, null);
    }

    public static Reply sendMessage(String threadId, String token, String text) {
        return call("POST", "/threads/" + threadId + "/messages",
                "{\"body\":\"" + esc(text) + "\"}", token);
    }

    public static Reply messages(String threadId, String token) {
        return call("GET", "/threads/" + threadId + "/messages", null, token);
    }

    public static Reply adminLogin(String password, String code) {
        String body = "{\"password\":\"" + esc(password) + "\""
                + (code == null || code.length() == 0 ? "" : ",\"code\":\"" + esc(code) + "\"") + "}";
        return call("POST", "/admin/login", body, null);
    }

    public static Reply adminThreads(String adminToken) {
        return call("GET", "/admin/threads", null, adminToken);
    }

    public static Reply adminMessages(String adminToken, String threadId) {
        return call("GET", "/admin/threads/" + threadId + "/messages", null, adminToken);
    }

    public static Reply adminDelete(String adminToken, String threadId) {
        return call("DELETE", "/admin/threads/" + threadId, null, adminToken);
    }

    public static Reply adminReply(String adminToken, String threadId, String text) {
        return call("POST", "/admin/threads/" + threadId + "/reply",
                "{\"body\":\"" + esc(text) + "\"}", adminToken);
    }

    /** The messages array out of a /messages reply, oldest first. Never null. */
    public static List<Object> messageList(Reply r) {
        Map<String, Object> o = r == null ? null : r.json();
        if (o == null) return new java.util.ArrayList<Object>();
        List<Object> l = Json.list(o.get("messages"));
        return l == null ? new java.util.ArrayList<Object>() : l;
    }

    public static String field(Map<String, Object> m, String k, String dflt) {
        return m == null ? dflt : Json.str(m, k, dflt);
    }
}
