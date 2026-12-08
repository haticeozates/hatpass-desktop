package com.cen302.eticket.i18n;

import java.util.Map;

/** Catalog entries added for security, data safety and pricing. English first, then Turkish. */
final class MessagesExtra {
  private MessagesExtra() {}

  static void register(Map<String, String[]> strings) {
    registerCorrectedLabels(strings);
    registerNavigation(strings);
    registerShopping(strings);
    registerAdministration(strings);
    put(strings, "err_pwd_min",
        "Password must have at least %d characters.", "Şifre en az %d karakter olmalıdır.");
    put(strings, "dialog_yes", "Yes", "Evet");
    put(strings, "dialog_no", "No", "Hayır");
    put(strings, "demo_mode_title", "Demo mode", "Demo modu");

    put(strings, "err_demo_credential",
        "This username and password pair is reserved for demo mode.",
        "Bu kullanıcı adı ve şifre çifti demo moduna ayrılmıştır.");
    put(strings, "err_login_required", "Please sign in again.", "Lütfen yeniden giriş yapın.");
    put(strings, "err_pwd_mismatch", "The passwords do not match.", "Şifreler eşleşmiyor.");
    put(strings, "password_repeat", "Repeat Password", "Şifre (tekrar)");
    put(strings, "admin_setup_title", "Create Administrator", "Yönetici Hesabı Oluştur");
    put(strings, "admin_setup_text",
        "No administrator can sign in yet. Create the administrator account for this data"
            + " folder. Demo accounts work only in demo mode.",
        "Henüz giriş yapabilen bir yönetici yok. Bu veri klasörü için yönetici hesabını"
            + " oluşturun. Demo hesapları yalnızca demo modunda çalışır.");
    put(strings, "msg_admin_created",
        "Administrator account created. You can now sign in.",
        "Yönetici hesabı oluşturuldu. Artık giriş yapabilirsiniz.");

    put(strings, "err_date_past",
        "The event date must be in the future.", "Etkinlik tarihi ileri bir tarih olmalıdır.");
    put(strings, "err_event_past",
        "This event has already taken place; tickets can no longer be bought.",
        "Bu etkinlik gerçekleşti; artık bilet satın alınamaz.");
    put(strings, "err_cancel_past",
        "Orders for events that have already taken place cannot be cancelled.",
        "Gerçekleşmiş etkinliklerin siparişleri iptal edilemez.");
    put(strings, "status_past_event", "Past event", "Geçmiş etkinlik");
    put(strings, "low_stock_chip", "Low stock", "Az kaldı");
    put(strings, "price_preview",
        "Tickets %s TL  -  discount %s TL  +  add-ons %s TL  =  total %s TL",
        "Bilet %s TL  -  indirim %s TL  +  ek hizmet %s TL  =  toplam %s TL");

    put(strings, "receipt_unit_price", "Unit Price", "Birim Fiyat");
    put(strings, "receipt_ticket_subtotal", "Ticket Subtotal", "Bilet Ara Toplamı");
    put(strings, "receipt_meal", "Meal", "Yemek");
    put(strings, "receipt_fast_track", "Fast Track", "Hızlı Geçiş");

    put(strings, "msg_migrated",
        "%d account password(s) from an older data file were converted to secure hashes.\n"
            + "A copy of the original file was kept at:\n%s\n"
            + "That copy still contains the old plain-text passwords; delete it once you no"
            + " longer need it.",
        "Eski bir veri dosyasındaki %d hesabın şifresi güvenli özete dönüştürüldü.\n"
            + "Orijinal dosyanın kopyası şurada korundu:\n%s\n"
            + "Bu kopya eski düz metin şifreleri içeriyor; ihtiyacınız kalmadığında silin.");
    put(strings, "legacy_import_prompt",
        "Data from an older version was found:\n%s\n\nCopy it to the new data folder?\n%s\n\n"
            + "The old file will not be changed or deleted.",
        "Eski sürümden kalan veri bulundu:\n%s\n\nYeni veri klasörüne kopyalansın mı?\n%s\n\n"
            + "Eski dosya değiştirilmez ve silinmez.");
    put(strings, "legacy_import_failed",
        "The old data could not be copied.", "Eski veri kopyalanamadı.");
    put(strings, "unreadable_prompt",
        "The data file could not be read:\n%s\n\nIt has not been changed. You can quit and"
            + " check the file, or keep it under a new name and start with an empty data file.",
        "Veri dosyası okunamadı:\n%s\n\nDosya değiştirilmedi. Çıkıp dosyayı kontrol"
            + " edebilir ya da onu yeni bir adla saklayıp boş bir veri dosyasıyla"
            + " başlayabilirsiniz.");
    put(strings, "unreadable_start_fresh",
        "Keep file and start empty", "Dosyayı sakla ve boş başla");
    put(strings, "unreadable_quit", "Quit", "Çık");
    put(strings, "unreadable_kept",
        "The unreadable file was kept as:\n%s", "Okunamayan dosya şu adla saklandı:\n%s");
    put(strings, "unreadable_failed",
        "The data could not be opened. Nothing was deleted.",
        "Veri açılamadı. Hiçbir şey silinmedi.");
  }

  /** Labels that were unclear or differed between English and Turkish. */
  private static void registerCorrectedLabels(Map<String, String[]> strings) {
    put(strings, "login_sub",
        "Sign in with your account or create a new user account.",
        "Hesabınızla giriş yapın veya yeni hesap oluşturun.");
    put(strings, "critical_stock_desc",
        "Stock of 5 or less", "Stok 5 veya altında");
    put(strings, "price", "Standard Price", "Standart Fiyat");
    put(strings, "stock", "Standard Stock", "Standart Stok");
    put(strings, "col_price", "Standard Price", "Standart Fiyat");
    put(strings, "col_stock", "Standard Stock", "Standart Stok");
    put(strings, "meal_addon", "Meal (+250 TL per ticket)", "Yemek (bilet başına +250 TL)");
    put(strings, "fast_track_addon",
        "Fast Track (+100 TL per ticket)", "Hızlı Geçiş (bilet başına +100 TL)");
    put(strings, "confirm_reset_demo",
        "All demo data (users, events, orders and promo codes) will be replaced with fresh"
            + " sample data. This cannot be undone. Continue?",
        "Tüm demo verileri (kullanıcılar, etkinlikler, siparişler ve kuponlar) yeni örnek"
            + " verilerle değiştirilecek. Bu işlem geri alınamaz. Devam edilsin mi?");
  }

  private static void registerNavigation(Map<String, String[]> strings) {
    put(strings, "brand_sub", "Event tickets", "Etkinlik biletleri");
    put(strings, "app_desc",
        "Concerts, theatre, conferences and workshops in one place.",
        "Konser, tiyatro, konferans ve atölyeler tek yerde.");
    put(strings, "nav_events", "Events", "Etkinlikler");
    put(strings, "nav_my_tickets", "My Tickets", "Biletlerim");
    put(strings, "nav_account", "Account", "Hesabım");
    put(strings, "nav_overview", "Overview", "Genel Bakış");
    put(strings, "nav_coupons", "Coupons", "Kuponlar");
    put(strings, "nav_sales", "Sales Reports", "Satış Raporları");
    put(strings, "nav_settings", "Settings", "Ayarlar");
    put(strings, "events_sub",
        "Discover upcoming events and pick your tickets.",
        "Yaklaşan etkinlikleri keşfedin, biletinizi seçin.");
    put(strings, "my_tickets_sub",
        "Your orders, receipts and cancellations.", "Siparişleriniz, makbuzlar ve iptaller.");
    put(strings, "account_sub",
        "Account details and preferences.", "Hesap bilgileri ve tercihler.");
    put(strings, "overview_sub",
        "Sales and stock at a glance.", "Satış ve stok durumu bir bakışta.");
    put(strings, "admin_events_sub",
        "Add, edit and restock events.", "Etkinlik ekleyin, düzenleyin ve stok ekleyin.");
    put(strings, "coupons_sub",
        "Create discount codes and switch them on or off.",
        "İndirim kodları oluşturun, açıp kapatın.");
    put(strings, "sales_sub",
        "All orders with the amounts recorded at purchase.",
        "Tüm siparişler, satın alma anında kaydedilen tutarlarla.");
    put(strings, "settings_sub",
        "Account and demo data settings.", "Hesap ve demo verisi ayarları.");
  }

  private static void registerShopping(Map<String, String[]> strings) {
    put(strings, "search_placeholder", "Search events or venues", "Etkinlik veya mekan ara");
    put(strings, "filter_on_sale", "Only events on sale", "Yalnızca satıştaki etkinlikler");
    put(strings, "events_count", "%d events", "%d etkinlik");
    put(strings, "card_from", "From", "Başlangıç");
    put(strings, "card_stock", "Standard %d · VIP %d", "Standart %d · VIP %d");
    put(strings, "purchase_title", "Buy tickets", "Bilet satın al");
    put(strings, "purchase_empty",
        "Select an event to see ticket options.",
        "Bilet seçeneklerini görmek için bir etkinlik seçin.");
    put(strings, "label_ticket_class", "Ticket class", "Bilet sınıfı");
    put(strings, "label_quantity", "Quantity", "Adet");
    put(strings, "label_addons", "Extras (per ticket)", "Ek hizmetler (bilet başına)");
    put(strings, "class_option", "%s · %s TL · %d left", "%s · %s TL · %d kaldı");
    put(strings, "class_sold_out", "%s · sold out", "%s · tükendi");
    put(strings, "promo_applied", "%s%% off the ticket price", "Bilet fiyatına %%%s indirim");
    put(strings, "line_tickets", "Tickets (%d × %s TL)", "Biletler (%d × %s TL)");
    put(strings, "line_discount", "Discount", "İndirim");
    put(strings, "line_addons", "Extras", "Ek hizmetler");
    put(strings, "line_total", "Total", "Toplam");
    put(strings, "no_payment_note",
        "No real payment is taken; only a ticket record is created on this computer.",
        "Gerçek ödeme alınmaz; yalnızca bu bilgisayarda bilet kaydı oluşturulur.");
    put(strings, "buy_confirm_btn", "Confirm purchase", "Satın almayı onayla");
    put(strings, "purchase_past",
        "This event has already taken place.", "Bu etkinlik gerçekleşti.");
    put(strings, "purchase_sold_out",
        "This event is sold out.", "Bu etkinliğin biletleri tükendi.");
    put(strings, "msg_purchase_done",
        "Order ETK-%d created. Total: %s TL.\nYou can find it under My Tickets.",
        "ETK-%d numaralı sipariş oluşturuldu. Toplam: %s TL.\n"
            + "Biletlerim bölümünde görebilirsiniz.");
    put(strings, "my_tickets_hint",
        "Only active orders for events that have not taken place can be cancelled.",
        "Yalnızca gerçekleşmemiş etkinliklere ait aktif siparişler iptal edilebilir.");
    put(strings, "account_profile", "Profile", "Profil");
    put(strings, "account_role", "Role", "Rol");
    put(strings, "role_admin", "Administrator", "Yönetici");
    put(strings, "role_user", "User", "Kullanıcı");
    put(strings, "account_mode", "Data mode", "Veri modu");
    put(strings, "mode_demo", "Demo (sample data)", "Demo (örnek veri)");
    put(strings, "mode_normal", "Normal", "Normal");
    put(strings, "account_preferences", "Preferences", "Tercihler");
    put(strings, "account_language", "Language", "Dil");
    put(strings, "delete_acc_desc",
        "Deactivates your account and cancels your active orders.",
        "Hesabınızı devre dışı bırakır ve aktif siparişlerinizi iptal eder.");
  }

  private static void registerAdministration(Map<String, String[]> strings) {
    put(strings, "upcoming_events", "Upcoming events", "Yaklaşan etkinlikler");
    put(strings, "recent_orders", "Recent orders", "Son siparişler");
    put(strings, "upcoming_events_desc",
        "The next events by date.", "Tarihe göre sıradaki etkinlikler.");
    put(strings, "recent_orders_desc",
        "The latest orders, cancelled ones included.", "İptal edilenler dahil en son siparişler.");
    put(strings, "orders_total", "Orders", "Siparişler");
    put(strings, "orders_total_desc", "All recorded orders", "Kayıtlı tüm siparişler");
    put(strings, "orders_cancelled", "Cancelled", "İptal edilen");
    put(strings, "orders_cancelled_desc", "Stock was returned", "Stok geri eklendi");
    put(strings, "editor_new_title", "New event", "Yeni etkinlik");
    put(strings, "editor_edit_title", "Edit: %s", "Düzenle: %s");
    put(strings, "editor_hint",
        "Select a row in the table to edit an event.",
        "Bir etkinliği düzenlemek için tablodan seçin.");
    put(strings, "save_event", "Save event", "Etkinliği kaydet");
    put(strings, "err_price_format",
        "enter prices as numbers, e.g. 450.00.", "fiyatları sayı olarak girin, örn. 450.00.");
    put(strings, "new_event_btn", "New event", "Yeni etkinlik");
    put(strings, "export_hint",
        "Each export is saved as a new file; earlier reports are kept.",
        "Her dışa aktarım yeni bir dosyaya kaydedilir; önceki raporlar korunur.");
    put(strings, "demo_settings_title", "Demo data", "Demo verisi");
    put(strings, "demo_settings_desc",
        "Replaces all demo users, events, orders and coupons with fresh sample data."
            + " You will be signed out.",
        "Tüm demo kullanıcıları, etkinlikleri, siparişleri ve kuponları yeni örnek verilerle"
            + " değiştirir. Oturumunuz kapatılır.");
    put(strings, "demo_settings_unavailable",
        "Sample data can only be restored when the app is started in demo mode.",
        "Örnek veriler yalnızca uygulama demo modunda başlatıldığında yenilenebilir.");
  }

  private static void put(Map<String, String[]> strings, String key, String en, String tr) {
    if (strings.containsKey(key)) {
      throw new IllegalStateException("Duplicate message key: " + key);
    }
    strings.put(key, new String[] {en, tr});
  }
}
