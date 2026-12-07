package com.yaqeen.trade;

import java.util.HashMap;

/** All user-facing copy, Arabic (default) and English. */
public final class Strings {
    private static final HashMap<String, String> AR = new HashMap<>();
    private static final HashMap<String, String> EN = new HashMap<>();

    private static void put(String k, String ar, String en) { AR.put(k, ar); EN.put(k, en); }

    static {
        put("app", "يقين", "Yaqeen");
        put("tagline", "شركة يقين للبيع بالجملة للمحلات والشركات", "Yaqeen — wholesale for shops and companies");
        put("tagline2", "كل ما تحتاجونه من قطع الغيار والإلكترونيات وإكسسوارات الموبايل واللابتوب.",
             "Everything you need in spare parts, electronics and mobile & laptop accessories.");
        put("hero_cta", "اطلب الآن", "Order now");
        put("hero_note", "أسعار الجملة وعروض خاصة عبر واتساب", "Wholesale prices and special offers on WhatsApp");

        put("tab_home", "الرئيسية", "Home");
        put("tab_cats", "الأقسام", "Sections");
        put("tab_cart", "السلة", "Cart");
        put("tab_contact", "تواصل", "Contact");

        put("search_hint", "ابحث عن منتج أو ماركة", "Search products or brands");
        put("all", "الكل", "All");
        put("products", "المنتجات", "Products");
        put("results", "نتائج البحث", "Search results");
        put("no_results", "لا توجد نتائج مطابقة", "No matching products");
        put("items_count", "منتج", "items");

        put("sections_title", "الأقسام", "Sections");
        put("sections_sub", "اختر القسم لعرض منتجاته", "Pick a section to see its products");
        put("products_in", "منتجات قسم", "Products in");

        put("add_to_cart", "أضف إلى السلة", "Add to cart");
        put("added", "تمت الإضافة إلى السلة", "Added to cart");
        put("qty", "الكمية", "Quantity");
        put("min_order", "أقل كمية للطلب", "Minimum order");
        put("unit", "الوحدة", "Unit");
        put("brand", "الماركة", "Brand");
        put("details", "التفاصيل", "Details");
        put("zoom_hint", "اضغط مرتين للتكبير", "Double tap to zoom");
        put("price_soon", "السعر قريباً", "Price coming soon");
        put("egp", "ج.م", "EGP");
        put("sizes", "المقاسات", "Sizes");
        put("err_address", "اكتب عنوان التوصيل", "Enter the delivery address");

        put("cart_title", "سلة الطلبات", "Your cart");
        put("cart_empty", "السلة فارغة", "Your cart is empty");
        put("cart_empty_sub", "تصفح المنتجات وأضف ما تحتاجه", "Browse the products and add what you need");
        put("browse", "تصفح المنتجات", "Browse products");
        put("remove", "حذف", "Remove");
        put("checkout", "بيانات الطلب", "Order details");
        put("name", "الاسم", "Name");
        put("phone", "رقم الموبايل", "Phone number");
        put("address", "العنوان", "Address");
        put("notes", "ملاحظات (اختياري)", "Notes (optional)");
        put("send_wa", "أرسل الطلب على واتساب", "Send order on WhatsApp");
        put("send_note", "سيُفتح واتساب برسالة الطلب جاهزة للإرسال. لا يوجد دفع داخل التطبيق.",
             "WhatsApp opens with the order ready to send. No payment in the app.");
        put("err_name", "اكتب الاسم", "Enter your name");
        put("err_phone", "اكتب رقم موبايل صحيح", "Enter a valid phone number");
        put("err_cart", "أضف منتجات للسلة أولاً", "Add products to the cart first");
        put("no_wa", "واتساب غير مثبت على الجهاز", "WhatsApp is not installed");
        put("wa_fallback", "تعذر فتح واتساب. رقمنا: 201273474911", "Could not open WhatsApp. Our number: 201273474911");

        put("contact_title", "تواصل معنا", "Contact us");
        put("about", "عن يقين", "About Yaqeen");
        put("about_body", "شركة يقين للبيع بالجملة للمحلات والشركات. نوفر قطع الغيار والإلكترونيات وإكسسوارات الموبايل واللابتوب بأسعار الجملة، مع توصيل لكل المحافظات.",
             "Yaqeen supplies shops and companies wholesale: spare parts, electronics and mobile & laptop accessories at wholesale prices, delivered nationwide.");
        put("wa_chat", "محادثة واتساب", "Chat on WhatsApp");
        put("chat_btn", "الشات مع يقين", "Chat with Yaqeen");
        put("contact_info", "بيانات التواصل", "Contact details");
        put("admin_link", "الإدارة", "Admin");
        put("admin_title", "إدارة الشات", "Chat admin");
        put("admin_password", "كلمة السر", "Password");
        put("admin_code", "كود الأوتنتيكيتور (لو مفعّل)", "Authenticator code (if set)");
        put("admin_login", "دخول", "Sign in");
        put("admin_logout", "خروج", "Sign out");
        put("admin_bad", "كلمة السر غلط", "Wrong password");
        put("admin_off", "الإدارة مقفولة على السيرفر", "Admin is not set up on the server yet");
        put("admin_expired", "الجلسة خلصت، ادخل تاني", "Session expired, sign in again");
        put("admin_loading", "بنجيب المحادثات…", "Loading threads…");
        put("admin_empty", "مفيش محادثات لسه.", "No threads yet.");
        put("admin_reply_hint", "اكتب الرد…", "Write a reply…");
        put("admin_delete", "حذف المحادثة", "Delete thread");
        put("chat_title", "الشات مع يقين", "Chat with Yaqeen");
        put("chat_intro", "اسأل عن أي منتج أو سعر وهنرد عليك هنا. الشات محتاج نت.", "Ask about any product or price and we answer here. Needs a connection.");
        put("chat_name", "اسمك", "Your name");
        put("chat_phone", "رقم الموبايل", "Phone number");
        put("chat_start", "ابدأ الشات", "Start chat");
        put("chat_send", "إرسال", "Send");
        put("chat_hint", "اكتب رسالتك…", "Type a message…");
        put("chat_sending", "بيتبعت…", "Sending…");
        put("chat_offline", "مفيش نت دلوقتي. رسالتك محفوظة وهتتبعت لوحدها أول ما النت يرجع.", "No connection. Your message is saved and will send itself when the network is back.");
        put("chat_empty", "ابعت أول رسالة.", "Send the first message.");
        put("chat_bad_phone", "اكتب رقم موبايل صح", "Enter a valid phone number");
        put("chat_bad_name", "اكتب اسمك", "Enter your name");
        put("chat_wait", "بنجهز الشات…", "Setting up…");
        put("language", "اللغة", "Language");
        put("arabic", "العربية", "العربية");
        put("english", "English", "English");
        put("developer", "تطوير", "Developer");
        put("version", "الإصدار", "Version");
        put("order_subject", "طلب جديد من تطبيق يقين", "New order from the Yaqeen app");
        put("order_name", "الاسم", "Name");
        put("order_phone", "الموبايل", "Phone");
        put("order_address", "العنوان", "Address");
        put("order_notes", "ملاحظات", "Notes");
        put("back", "رجوع", "Back");
        put("total_items", "إجمالي القطع", "Total pieces");
    }

    private Strings() {}

    public static String t(String key) {
        HashMap<String, String> m = Store.get().isArabic() ? AR : EN;
        String v = m.get(key);
        return v != null ? v : key;
    }
}
