import com.yaqeen.trade.Model;
import com.yaqeen.trade.Remote;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Runs the catalogue refresh logic on a plain JVM, with no phone and no network.
 * Proves the "site is down / reply is garbage / reply is stale" paths leave the bundled
 * catalogue untouched, and that a newer reply is applied without losing bundled photos.
 */
public final class RemoteTest {
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failed++;
    }

    public static void main(String[] args) throws Exception {
        String bundledJson = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
        Model bundled = Model.parse(bundledJson);
        check("bundled catalogue parses", bundled != null);
        check("bundled has 27 products", bundled != null && bundled.products.size() == 27);
        int withPhoto = 0;
        for (Model.Product p : bundled.products) if (!p.img.isEmpty()) withPhoto++;
        check("every bundled product has a photo path", withPhoto == 27);

        String dead = Remote.fetch("http://127.0.0.1:9/app/catalog.json", 800, 800);
        check("unreachable site returns null (no exception, no hang)", dead == null);
        check("unreachable site changes nothing", Model.mergeIfNewer(bundled, dead) == null);

        check("garbage reply is ignored", Model.mergeIfNewer(bundled, "<html>503</html>") == null);
        check("empty reply is ignored", Model.mergeIfNewer(bundled, "") == null);
        check("truncated json is ignored", Model.mergeIfNewer(bundled, "{\"version\":99,\"products\":[") == null);
        check("catalogue with no products is ignored",
                Model.mergeIfNewer(bundled, "{\"version\":99,\"categories\":[{\"id\":\"c1\"}],\"products\":[]}") == null);

        Model current = Model.parse(bundledJson.replaceFirst("\\{", "{\"version\":5,"));
        String same = bundledJson.replaceFirst("\\{", "{\"version\":5,");
        check("same version is ignored", Model.mergeIfNewer(current, same) == null);
        String older = bundledJson.replaceFirst("\\{", "{\"version\":3,");
        check("older version is ignored", Model.mergeIfNewer(current, older) == null);
        check("the bundled catalogue itself carries version 0", bundled.version == 0);

        String newer = "{\"version\":999999,\"updated\":\"2026-12-07T00:00:00Z\","
                + "\"whatsapp\":\"201273474911\","
                + "\"categories\":[{\"id\":\"c1\",\"ar\":\"كابلات\",\"en\":\"Cables\"}],"
                + "\"products\":["
                + "{\"id\":1,\"cat\":\"c1\",\"ar\":\"منتج جديد\",\"en\":\"New product\",\"brand\":\"UGREEN\","
                + "\"unitAr\":\"قطعة\",\"unitEn\":\"piece\",\"min\":20,\"descAr\":\"وصف\",\"descEn\":\"desc\","
                + "\"img\":\"img/p1.jpg\",\"imgUrl\":\"https://example.com/p1.jpg\",\"imgv\":\"abc123\"},"
                + "{\"id\":2,\"cat\":\"c1\",\"ar\":\"منتج بدون صورة\",\"en\":\"No photo\",\"min\":10}"
                + "]}";
        Model applied = Model.mergeIfNewer(bundled, newer);
        check("newer catalogue is applied", applied != null && applied.version == 999999);
        check("applied catalogue keeps the bundled photo for a product with no remote image",
                applied != null && "img/p2.jpg".equals(applied.product(2).img));
        check("applied catalogue carries the remote photo url",
                applied != null && "https://example.com/p1.jpg".equals(applied.product(1).imgUrl));
        check("a product with a remote photo still has a bundled fallback",
                applied != null && !applied.product(1).img.isEmpty());
        check("re-applying the same reply is a no-op", Model.mergeIfNewer(applied, newer) == null);

        System.out.println(failed == 0 ? "ALL_TESTS_PASSED" : (failed + " TEST(S) FAILED"));
        if (failed != 0) System.exit(1);
    }
}
