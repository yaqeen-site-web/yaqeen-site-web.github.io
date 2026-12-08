package com.yaqeen.trade;

import java.util.HashMap;

/**
 * All user-facing copy, Arabic (default) and English.
 *
 * House style for the Arabic: professional retail Arabic (the register Egyptian B2B shops and
 * marketplaces use), one term per concept, Western digits, Arabic comma "،", and no phrase that
 * repeats a word. Terms: السلة = cart, الطلب = order, القسم = section, المنتج = product.
 */
public final class Strings {
    private static final HashMap<String, String> AR = new HashMap<>();
    private static final HashMap<String, String> EN = new HashMap<>();

    private static void put(String k, String ar, String en) { AR.put(k, ar); EN.put(k, en); }

    static {
        put("app", "يقين", "Yaqeen");
        put("tagline", "شركة يقين للبيع بالجملة للمحلات والشركات", "Yaqeen — wholesale supplier to shops and companies");
        put("tagline2", "قطع غيار وإلكترونيات وإكسسوارات موبايل ولابتوب بأسعار الجملة.",
             "Spare parts, electronics, and mobile and laptop accessories at wholesale prices.");
        put("hero_cta", "اطلب الآن", "Order now");
        put("hero_note", "أسعار الجملة والعروض الخاصة عبر واتساب", "Wholesale prices and special offers on WhatsApp");

        put("tab_home", "الرئيسية", "Home");
        put("tab_cats", "الأقسام", "Sections");
        put("tab_cart", "السلة", "Cart");
        put("tab_contact", "تواصل", "Contact");

        put("search_hint", "ابحث عن منتج أو ماركة", "Search for a product or brand");
        put("all", "الكل", "All");
        put("products", "المنتجات", "Products");
        put("results", "نتائج البحث", "Search results");
        put("no_results", "لا توجد نتائج مطابقة", "No matching products");
        put("items_count", "منتج", "items");

        put("sections_title", "الأقسام", "Sections");
        put("sections_sub", "اختر القسم لعرض منتجاته", "Choose a section to see its products");
        put("products_in", "منتجات قسم", "Products in");

        put("add_to_cart", "أضف إلى السلة", "Add to cart");
        put("share_item", "شارك الصنف على واتساب", "Share this item on WhatsApp");
        put("share_head", "طلب سعر من تطبيق يقين", "Quote request from the Yaqeen app");
        put("share_items", "الأصناف:", "Items:");
        put("share_ref", "المنتج رقم", "Item no.");
        put("added", "تمت الإضافة إلى السلة", "Added to cart");
        put("qty", "الكمية", "Quantity");
        put("min_order", "الحد الأدنى للطلب", "Minimum order");
        put("unit", "الوحدة", "Unit");
        put("brand", "الماركة", "Brand");
        put("details", "التفاصيل", "Details");
        put("zoom_hint", "اضغط مرتين للتكبير", "Double tap to zoom");
        put("price_soon", "السعر قريباً", "Price coming soon");
        put("egp", "ج.م", "EGP");
        put("sizes", "المقاسات", "Sizes");
        put("err_address", "أدخل عنوان التوصيل", "Enter the delivery address");

        put("cart_title", "السلة", "Cart");
        put("cart_empty", "السلة فارغة", "Your cart is empty");
        put("cart_empty_sub", "تصفّح المنتجات وأضف ما تحتاجه", "Browse the products and add what you need");
        put("browse", "تصفّح المنتجات", "Browse products");
        put("remove", "حذف", "Remove");
        put("checkout", "متابعة الطلب", "Continue order");
        put("name", "الاسم", "Name");
        put("phone", "رقم الموبايل", "Phone number");
        put("address", "العنوان", "Address");
        put("notes", "ملاحظات (اختياري)", "Notes (optional)");
        put("send_wa", "أرسل الطلب عبر واتساب", "Send the order on WhatsApp");
        put("send_note", "سيُفتح واتساب برسالة الطلب جاهزة للإرسال. لا يوجد دفع داخل التطبيق.",
             "WhatsApp opens with the order ready to send. There is no payment inside the app.");
        put("err_name", "أدخل الاسم", "Enter your name");
        put("err_phone", "أدخل رقم موبايل صحيح", "Enter a valid phone number");
        put("err_cart", "أضف منتجات إلى السلة أولاً", "Add products to the cart first");
        put("no_wa", "تطبيق واتساب غير مثبت على هذا الجهاز", "WhatsApp is not installed on this device");
        put("wa_fallback", "تعذر فتح واتساب. رقمنا: 201273474911", "Could not open WhatsApp. Our number: 201273474911");

        put("contact_title", "تواصل معنا", "Contact us");
        put("about", "عن يقين", "About Yaqeen");
        put("about_body", "شركة يقين للبيع بالجملة للمحلات والشركات. نوفر قطع الغيار والإلكترونيات وإكسسوارات الموبايل واللابتوب بأسعار الجملة، مع التوصيل إلى جميع المحافظات.",
             "Yaqeen supplies shops and companies wholesale: spare parts, electronics, and mobile and laptop accessories at wholesale prices, delivered to all governorates.");
        put("wa_chat", "محادثة واتساب", "Chat on WhatsApp");
        put("chat_btn", "المحادثة مع يقين", "Chat with Yaqeen");
        put("contact_info", "بيانات التواصل", "Contact details");

        put("admin_link", "الإدارة", "Admin");
        put("admin_title", "إدارة المحادثات", "Chat admin");
        put("admin_password", "كلمة المرور", "Password");
        put("admin_code", "رمز المصادقة (إن كان مفعّلاً)", "Authenticator code (if enabled)");
        put("admin_login", "تسجيل الدخول", "Sign in");
        put("admin_logout", "تسجيل الخروج", "Sign out");
        put("admin_bad", "كلمة المرور غير صحيحة", "Wrong password");
        put("admin_off", "لوحة الإدارة غير مفعّلة على الخادم", "Admin is not set up on the server yet");
        put("admin_expired", "انتهت الجلسة، سجّل الدخول من جديد", "Session expired, sign in again");
        put("admin_loading", "جارٍ تحميل المحادثات", "Loading threads");
        put("admin_empty", "لا توجد محادثات حتى الآن", "No threads yet");
        put("admin_reply_hint", "اكتب الرد", "Write a reply");
        put("admin_delete", "حذف المحادثة", "Delete thread");
        put("admin_back_list", "‹ كل المحادثات", "‹ All threads");

        put("chat_title", "المحادثة مع يقين", "Chat with Yaqeen");
        put("chat_intro", "اسأل عن أي منتج أو سعر، وسنرد عليك هنا. تحتاج المحادثة إلى اتصال بالإنترنت.",
             "Ask about any product or price and we answer here. A connection is needed.");
        put("chat_name", "الاسم", "Your name");
        put("chat_phone", "رقم الموبايل", "Phone number");
        put("chat_start", "ابدأ المحادثة", "Start chat");
        put("chat_send", "إرسال", "Send");
        put("chat_hint", "اكتب رسالتك", "Type your message");
        put("chat_sending", "جارٍ الإرسال", "Sending");
        put("chat_offline", "لا يوجد اتصال بالإنترنت. رسالتك محفوظة وستُرسل تلقائياً عند عودة الاتصال.",
             "No connection. Your message is saved and will send itself when the network returns.");
        put("chat_empty", "أرسل أول رسالة.", "Send the first message.");
        put("chat_bad_phone", "أدخل رقم موبايل صحيح", "Enter a valid phone number");
        put("chat_bad_name", "أدخل اسمك", "Enter your name");
        put("chat_wait", "جارٍ تجهيز المحادثة", "Setting up");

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

    /** Counts that read correctly in Arabic: 1 منتج واحد · 2 منتجان · 5 منتجات · 25 منتجاً. */
    public static String items(int n) {
        if (!Store.get().isArabic()) return n + (n == 1 ? " item" : " items");
        if (n == 1) return "منتج واحد";
        if (n == 2) return "منتجان";
        if (n >= 3 && n <= 10) return n + " منتجات";
        return n + " منتجاً";
    }
}
