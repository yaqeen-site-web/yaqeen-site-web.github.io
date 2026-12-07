import com.yaqeen.trade.ChatApi;
import com.yaqeen.trade.Json;
import java.util.List;
import java.util.Map;

/** Runs the app's own chat client against the live server. No Android, no mocks. */
public final class ChatApiTest {
    static int pass = 0, fail = 0;

    static void check(String name, boolean ok, String extra) {
        if (ok) { pass++; System.out.println("  ok   " + name); }
        else { fail++; System.out.println("  FAIL " + name + (extra == null ? "" : " :: " + extra)); }
    }

    public static void main(String[] a) {
        ChatApi.Reply h = ChatApi.health();
        check("server answers /health", h.ok(), "status " + h.status);

        String phone = "2010000009" + (System.currentTimeMillis() % 100);
        ChatApi.Reply t = ChatApi.createThread(phone, "تجربة التطبيق");
        Map<String, Object> to = t.json();
        String id = ChatApi.field(to, "threadId", null);
        String tok = ChatApi.field(to, "token", null);
        check("thread created from the app client", t.ok() && id != null && tok != null, "status " + t.status + " body " + t.body);

        ChatApi.Reply s1 = ChatApi.sendMessage(id, tok, "عايز باور بانك");
        check("message sent", s1.ok(), "status " + s1.status);

        String botText = "";
        ChatApi.Reply m1 = ChatApi.messages(id, tok);
        List<Object> list = ChatApi.messageList(m1);
        for (Object o : list) {
            Map<String, Object> msg = Json.obj(o);
            if ("bot".equals(Json.str(msg, "author", ""))) botText = Json.str(msg, "body", "");
        }
        check("bot answered the customer", botText.length() > 20, "bot text was: " + botText);
        check("bot answer names a real product", botText.contains("•"), botText);

        ChatApi.Reply s2 = ChatApi.sendMessage(id, tok, "الشحن بكام");
        List<Object> list2 = ChatApi.messageList(ChatApi.messages(id, tok));
        String faq = "";
        for (Object o : list2) {
            Map<String, Object> msg = Json.obj(o);
            if ("bot".equals(Json.str(msg, "author", ""))) faq = Json.str(msg, "body", "");
        }
        check("second question also answered", s2.ok() && faq.length() > 10, faq);

        ChatApi.Reply bad = ChatApi.messages(id, "not-a-real-token");
        check("bad token is refused", bad.status == 401, "status " + bad.status);

        ChatApi.Reply admin = ChatApi.adminLogin("wrong-password", null);
        check("admin stays closed", admin.status == 503 || admin.status == 401, "status " + admin.status);

        System.out.println("\nthread " + id + " / phone " + phone);
        System.out.println("last bot reply: " + (faq.length() > 120 ? faq.substring(0, 120) + "..." : faq));
        System.out.println("\nCHAT_" + (fail == 0 ? "PASSED" : "FAILED") + " (" + pass + " checks, " + fail + " failed)");
        if (fail != 0) System.exit(1);
    }
}
