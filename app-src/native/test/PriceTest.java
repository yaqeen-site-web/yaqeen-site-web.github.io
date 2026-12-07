import com.yaqeen.trade.Model;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Price, old price and size checks for the catalogue merge. Runs on the JVM, no Android. */
public final class PriceTest {
    private static int pass = 0, fail = 0;

    private static void check(String what, boolean ok) {
        if (ok) { pass++; System.out.println("  ok   " + what); }
        else { fail++; System.out.println("  FAIL " + what); }
    }

    private static String doc(int version, String pricePart, String sizesPart) {
        return "{\"version\":" + version + ",\"updated\":\"2026-12-07T00:00:00Z\","
             + "\"categories\":[{\"id\":\"c1\",\"ar\":\"كابلات\",\"en\":\"Cables\"}],"
             + "\"products\":[{\"id\":1,\"cat\":\"c1\",\"ar\":\"كابل\",\"en\":\"Cable\","
             + "\"min\":20,\"img\":\"img/p1.jpg\"" + pricePart + sizesPart + "}]}";
    }

    public static void main(String[] args) throws Exception {
        String bundled = new String(Files.readAllBytes(Paths.get("assets/catalog.json")), "UTF-8");
        Model base = Model.parse(bundled);
        check("bundled catalogue parses", base != null && base.products.size() == 27);
        Model.Product bp = base.product(1);
        check("bundled product has price 0 and no sizes", bp.price == 0 && bp.sizes.isEmpty());
        check("bundled product reports 'coming soon'", bp.priceFor(-1) == 0);

        // a newer document that carries a price and sizes
        Model m1 = Model.mergeIfNewer(base, doc(999001,
                ",\"price\":120,\"old\":150",
                ",\"sizes\":[{\"ar\":\"1 متر\",\"en\":\"1 m\",\"price\":120},"
                + "{\"ar\":\"2 متر\",\"en\":\"2 m\",\"price\":210}]"));
        check("newer document applies", m1 != null);
        Model.Product p1 = m1.product(1);
        check("price carried", p1.price == 120);
        check("old price carried", p1.old == 150);
        check("two sizes carried", p1.sizes.size() == 2);
        check("size label ar/en", p1.sizes.get(1).ar.equals("2 متر") && p1.sizes.get(1).en.equals("2 m"));
        check("size price used when set", p1.priceFor(1) == 210);
        check("product price used when size price is 0", p1.priceFor(-1) == 120);
        check("old price hidden when it is not above the price", p1.oldFor(1) == 0 && p1.oldFor(-1) == 150);

        // a newer document that simply omits the keys: the bundled values stay
        Model withPrice = Model.mergeIfNewer(base, doc(999002, ",\"price\":120", ""));
        Model m2 = Model.mergeIfNewer(withPrice, doc(999003, "", ""));
        check("omitted price keeps the previous price", m2 != null && m2.product(1).price == 120);
        check("omitted sizes keep the previous sizes", m2.product(1).sizes.size() == 0);

        // a newer document that clears the price on purpose: 0 is respected, no stale price
        Model m3 = Model.mergeIfNewer(withPrice, doc(999004, ",\"price\":0", ""));
        check("explicit price 0 is respected (coming soon, not a stale price)",
                m3 != null && m3.product(1).price == 0);

        // photo fallback still holds with the new fields
        check("bundled photo kept when the refresh has none",
                m1.product(1).img.equals("img/p1.jpg"));

        System.out.println(fail == 0 ? "PRICE_TESTS_PASSED (" + pass + " checks)"
                                     : "PRICE_TESTS_FAILED (" + fail + " of " + (pass + fail) + ")");
        if (fail != 0) System.exit(1);
    }
}
