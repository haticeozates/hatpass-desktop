package com.cen302.eticket.i18n;

import java.util.HashMap;
import java.util.Map;

public class Messages {
    private static final Messages INSTANCE = new Messages();

    private boolean turkish = true;

    private final Map<String, String[]> strings = new HashMap<>();

    {
        strings.put("app_title",
                new String[] { "HatPass E-Ticket Platform", "HatPass E-Bilet Platformu" });
        strings.put("final_project", new String[] { "PREMIUM EDITION", "PREMIUM S\u00dcR\u00dcM" });
        strings.put("app_name", new String[] { "HatPass E-Ticket", "HatPass E-Bilet" });
        strings.put("feature_admin",
                new String[] { "Standard and VIP ticket options", "Standart ve VIP bilet se\u00e7enekleri" });
        strings.put("feature_user",
                new String[] { "Search by event name and category", "Etkinlik ad\u0131 ve kategoriye g\u00f6re arama" });
        strings.put("feature_docs",
                new String[] { "Promo codes, receipts, and reports", "Kupon, bilet kayd\u0131 ve raporlar" });
        strings.put("login_feature_title", new String[] { "Project Highlights", "Proje \u00d6zellikleri" });
        strings.put("switch_to_english", new String[] { "English", "English" });
        strings.put("switch_to_turkish", new String[] { "T\u00fcrk\u00e7e", "T\u00fcrk\u00e7e" });

        strings.put("welcome", new String[] { "Welcome back", "Tekrar Ho\u015f Geldiniz" });
        strings.put("login_helper", new String[] { "", "" });
        strings.put("username", new String[] { "Username", "Kullan\u0131c\u0131 Ad\u0131" });
        strings.put("password", new String[] { "Password", "\u015eifre" });
        strings.put("login_btn", new String[] { "Login", "Giri\u015f Yap" });
        strings.put("register_btn", new String[] { "Register User", "Kay\u0131t Ol" });

        strings.put("brand_name", new String[] { "HATPASS", "HATPASS" });
        strings.put("admin_workspace", new String[] { "Admin Workspace", "Y\u00f6netici Paneli" });
        strings.put("user_workspace", new String[] { "User Workspace", "Kullan\u0131c\u0131 Paneli" });
        strings.put("signed_in", new String[] { "Signed in as %s", "%s olarak giri\u015f yap\u0131ld\u0131" });
        strings.put("change_pwd", new String[] { "Change Password", "\u015eifre De\u011fi\u015ftir" });
        strings.put("logout", new String[] { "Logout", "\u00c7\u0131k\u0131\u015f Yap" });
        strings.put("delete_acc", new String[] { "Delete Account", "Hesab\u0131 Sil" });

        strings.put("admin_title", new String[] { "Admin Dashboard", "Y\u00f6netici Paneli" });
        strings.put("admin_desc", new String[] { "Define ticket information, inspect stock, and monitor sales reports.",
                "Bilet bilgilerini tan\u0131mlay\u0131n, stoklar\u0131 inceleyin ve sat\u0131\u015f raporlar\u0131n\u0131 izleyin." });
        strings.put("active_rev", new String[] { "Active Revenue", "Aktif Gelir" });
        strings.put("active_rev_desc",
                new String[] { "Excluding cancelled orders", "\u0130ptaller hari\u00e7" });
        strings.put("tickets_sold", new String[] { "Tickets Sold", "Sat\u0131lan Biletler" });
        strings.put("tickets_sold_desc", new String[] { "Active tickets in total", "Toplam aktif bilet" });
        strings.put("avail_stock", new String[] { "Available Stock", "Mevcut Stok" });
        strings.put("avail_stock_desc",
                new String[] { "Left across all events", "T\u00fcm etkinliklerde kalan" });
        strings.put("events", new String[] { "Events", "Etkinlikler" });
        strings.put("events_desc", new String[] { "Events on sale or listed", "Listelenen etkinlik" });
        strings.put("critical_stock", new String[] { "Critical Stock", "Kritik Stok" });

        strings.put("editor_title", new String[] { "Ticket Editor", "Bilet D\u00fczenleyici" });
        strings.put("editor_desc", new String[] { "Create or update activity, time, price, and stock information.",
                "Aktivite, zaman, fiyat ve stok bilgilerini olu\u015fturun veya g\u00fcncelleyin." });
        strings.put("activity", new String[] { "Activity", "Aktivite" });
        strings.put("venue", new String[] { "Venue", "Mekan" });
        strings.put("date_time", new String[] { "Date Time", "Tarih ve Saat" });
        strings.put("create_ticket", new String[] { "Create Ticket", "Bilet Olu\u015ftur" });
        strings.put("update_ticket", new String[] { "Update Selected", "Se\u00e7iliyi G\u00fcncelle" });
        strings.put("export_csv", new String[] { "Export Sales CSV", "Sat\u0131\u015f Raporunu \u0130ndir (CSV)" });
        strings.put("clear_form", new String[] { "New Ticket / Clear", "Yeni Bilet / Temizle" });

        strings.put("inventory", new String[] { "Ticket Inventory", "Bilet Envanteri" });
        strings.put("inventory_desc",
                new String[] { "Select a ticket row to edit it.", "D\u00fczenlemek i\u00e7in tablodan bir bilet se\u00e7in." });
        strings.put("sales_report", new String[] { "Sales Report", "Sat\u0131\u015f Raporu" });
        strings.put("sales_report_desc", new String[] { "Cancelled orders stay visible for audit.",
                "\u0130ptal edilen sipari\u015fler denetim i\u00e7in g\u00f6r\u00fcn\u00fcr kal\u0131r." });

        strings.put("user_title", new String[] { "User Dashboard", "Kullan\u0131c\u0131 Paneli" });
        strings.put("user_desc", new String[] { "Search events, buy tickets, and cancel your own orders.",
                "Etkinlikleri aray\u0131n, bilet sat\u0131n al\u0131n ve sipari\u015flerinizi iptal edin." });
        strings.put("my_orders", new String[] { "My Active Orders", "Aktif Sipari\u015flerim" });
        strings.put("my_orders_desc",
                new String[] { "Orders that can still be cancelled", "Hala iptal edilebilen sipari\u015fler" });
        strings.put("my_spent", new String[] { "My Spending", "Harcamalar\u0131m" });
        strings.put("my_spent_desc", new String[] { "Active order total", "Aktif sipari\u015flerinizin toplam tutar\u0131" });
        strings.put("tickets_owned", new String[] { "Tickets Owned", "Sahip Olunan Biletler" });
        strings.put("tickets_owned_desc",
                new String[] { "Total active ticket quantity", "Toplam aktif bilet miktar\u0131n\u0131z" });

        strings.put("search_label", new String[] { "Search", "Ara" });
        strings.put("search_btn", new String[] { "Search", "Ara" });
        strings.put("qty_label", new String[] { "Quantity", "Adet" });
        strings.put("buy_btn", new String[] { "Buy Selected Ticket", "Se\u00e7ili Bileti Al" });
        strings.put("cancel_btn", new String[] { "Cancel Selected Order", "Se\u00e7ili Sipari\u015fi \u0130ptal Et" });
        strings.put("avail_tickets", new String[] { "Available Tickets", "Mevcut Biletler" });
        strings.put("avail_tickets_desc",
                new String[] { "Search by activity name or venue, then buy the selected ticket.",
                        "Aktivite veya mekana g\u00f6re aray\u0131n, ard\u0131ndan se\u00e7ili bileti sat\u0131n al\u0131n." });
        strings.put("order_hist", new String[] { "My Orders", "Sipari\u015flerim" });
        strings.put("order_hist_desc",
                new String[] { "Your purchases and cancellation history.", "Sat\u0131n alma ve iptal ge\u00e7mi\u015finiz." });

        strings.put("col_id", new String[] { "ID", "ID" });
        strings.put("col_code", new String[] { "Code", "Kod" });
        strings.put("col_user", new String[] { "User", "Kullan\u0131c\u0131" });
        strings.put("col_activity", new String[] { "Activity", "Aktivite" });
        strings.put("col_venue", new String[] { "Venue", "Mekan" });
        strings.put("col_date", new String[] { "Date Time", "Tarih ve Saat" });
        strings.put("col_status", new String[] { "Status", "Durum" });
        strings.put("col_qty", new String[] { "Quantity", "Adet" });
        strings.put("col_total", new String[] { "Total", "Toplam" });
        strings.put("col_pur_date", new String[] { "Date", "Sat\u0131n Alma Tarihi" });

        strings.put("available", new String[] { "Available", "Mevcut" });
        strings.put("sold_out", new String[] { "Sold Out", "T\u00fckendi" });
        strings.put("deleted_ticket", new String[] { "Deleted Ticket", "Silinmi\u015f Bilet" });
        strings.put("unknown_user", new String[] { "Unknown", "Bilinmeyen" });
        strings.put("no_records", new String[] { "No records found", "Kay\u0131t bulunamad\u0131" });
        strings.put("status_active", new String[] { "Active", "Aktif" });
        strings.put("status_cancelled", new String[] { "Cancelled", "\u0130ptal" });

        strings.put("dialog_info_title", new String[] { "Information", "Bilgi" });
        strings.put("dialog_error_title", new String[] { "Error", "Hata" });
        strings.put("dialog_confirm_title", new String[] { "Confirm", "Onay" });
        strings.put("curr_pwd", new String[] { "Current Password", "Mevcut \u015eifre" });
        strings.put("new_pwd", new String[] { "New Password", "Yeni \u015eifre" });
        strings.put("del_acc_prompt", new String[] { "Your account and active orders will be cancelled. Continue?",
                "Hesab\u0131n\u0131z ve aktif sipari\u015fleriniz iptal edilecek. Devam edilsin mi?" });

        strings.put("err_user_exists", new String[] { "Username already exists.", "Bu kullan\u0131c\u0131 ad\u0131 zaten al\u0131nm\u0131\u015f." });
        strings.put("err_pwd_incorrect", new String[] { "Current password is incorrect.", "Mevcut \u015fifre hatal\u0131." });
        strings.put("err_pwd_short", new String[] { "New password must have at least 4 characters.",
                "Yeni \u015fifre en az 4 karakter uzunlu\u011funda olmal\u0131d\u0131r." });
        strings.put("err_admin_del", new String[] { "Admin account cannot be deleted from this screen.",
                "Y\u00f6netici hesab\u0131 bu ekrandan silinemez." });
        strings.put("err_admin_required",
                new String[] { "Access denied: administrator permission is required.",
                        "Eri\u015fim reddedildi: y\u00f6netici yetkisi gereklidir." });
        strings.put("err_user_short", new String[] { "Username must have at least 3 characters.",
                "Kullan\u0131c\u0131 ad\u0131 en az 3 karakter uzunlu\u011funda olmal\u0131d\u0131r." });

        strings.put("err_qty_zero",
                new String[] { "Quantity must be greater than zero.", "Adet s\u0131f\u0131rdan b\u00fcy\u00fck olmal\u0131d\u0131r." });
        strings.put("err_not_avail", new String[] { "Ticket is not available.", "Bilet \u015fu anda mevcut de\u011fil." });
        strings.put("err_no_stock", new String[] { "Not enough stock available.", "Yeterli stok yok." });
        strings.put("err_wrong_user",
                new String[] { "This order belongs to another user.", "Bu sipari\u015f ba\u015fka bir kullan\u0131c\u0131ya ait." });
        strings.put("err_already_cancelled",
                new String[] { "Order is already cancelled.", "Sipari\u015f zaten iptal edilmi\u015f." });
        strings.put("err_ticket_gone", new String[] { "Ticket no longer exists.", "Bilet art\u0131k mevcut de\u011fil." });
        strings.put("err_act_short", new String[] { "Activity name must have at least 3 characters.",
                "Aktivite ad\u0131 en az 3 karakter olmal\u0131d\u0131r." });
        strings.put("err_ven_short",
                new String[] { "Venue must have at least 2 characters.", "Mekan en az 2 karakter olmal\u0131d\u0131r." });
        strings.put("err_date_req",
                new String[] { "Event date and time is required.", "Etkinlik tarihi ve saati gereklidir." });
        strings.put("err_price_zero",
                new String[] { "Price must be greater than zero.", "Fiyat s\u0131f\u0131rdan b\u00fcy\u00fck olmal\u0131d\u0131r." });
        strings.put("err_stock_neg", new String[] { "Stock cannot be negative.", "Stok negatif olamaz." });

        strings.put("msg_invalid_login",
                new String[] { "Invalid username or password.", "Ge\u00e7ersiz kullan\u0131c\u0131 ad\u0131 veya \u015fifre." });
        strings.put("msg_acc_created", new String[] { "Account created. You can login as %s.",
                "Hesap olu\u015fturuldu. %s olarak giri\u015f yapabilirsiniz." });
        strings.put("msg_pwd_changed", new String[] { "Password changed.", "\u015eifre de\u011fi\u015ftirildi." });
        strings.put("msg_acc_deleted", new String[] { "Account deleted.", "Hesap silindi." });
        strings.put("msg_ticket_created", new String[] { "Ticket created.", "Bilet ba\u015far\u0131yla olu\u015fturuldu." });
        strings.put("msg_promo_created", new String[] { "Promo code created.", "Kupon ba\u015far\u0131yla olu\u015fturuldu." });
        strings.put("msg_err_create", new String[] { "Could not create ticket: ", "Bilet olu\u015fturulamad\u0131: " });
        strings.put("msg_sel_ticket", new String[] { "Please select a ticket first.", "L\u00fctfen \u00f6nce bir bilet se\u00e7in." });
        strings.put("msg_ticket_updated", new String[] { "Ticket updated.", "Bilet g\u00fcncellendi." });
        strings.put("msg_err_update", new String[] { "Could not update ticket: ", "Bilet g\u00fcncellenemedi: " });
        strings.put("msg_ticket_bought", new String[] { "Ticket purchased. E-ticket code: ETK-%s",
                "Bilet sat\u0131n al\u0131nd\u0131. E-bilet kodunuz: ETK-%s" });
        strings.put("msg_sel_order",
                new String[] { "Please select an order first.", "L\u00fctfen \u00f6nce bir sipari\u015f se\u00e7in." });
        strings.put("msg_order_not_found", new String[] { "Order could not be found.", "Sipari\u015f bulunamad\u0131." });
        strings.put("msg_order_cancelled",
                new String[] { "Order cancelled and stock restored.", "Sipari\u015f iptal edildi ve stok geri y\u00fcklendi." });
        strings.put("msg_csv_exported",
                new String[] { "Sales report exported to %s", "Sat\u0131\u015f raporu \u015furaya aktar\u0131ld\u0131: %s" });
        strings.put("msg_err_csv",
                new String[] { "Could not export sales report: ", "Sat\u0131\u015f raporu d\u0131\u015fa aktar\u0131lamad\u0131: " });
        strings.put("msg_err_receipt", new String[] { "Could not save receipt: ", "Bilet kaydedilemedi: " });
        strings.put("csv_sales_header",
                new String[] { "Order ID,E-Ticket Code,User,Activity,Class,Quantity,Total,Promo Code,Discount,Status,Purchase Time,Ticket Subtotal,Add-on Total",
                        "Sipari\u015f ID,E-Bilet Kodu,Kullan\u0131c\u0131,Etkinlik,S\u0131n\u0131f,Adet,Toplam,Kupon Kodu,\u0130ndirim,Durum,Sat\u0131n Alma Tarihi,Bilet Ara Toplam\u0131,Ek Hizmet Toplam\u0131" });

        strings.put("category", new String[] { "Category", "Kategori" });
        strings.put("col_category", new String[] { "Category", "Kategori" });
        strings.put("category_all", new String[] { "All", "Hepsi" });
        strings.put("Concert", new String[] { "Concert", "Konser" });
        strings.put("Theater", new String[] { "Theater", "Tiyatro" });
        strings.put("Conference", new String[] { "Conference", "Konferans" });
        strings.put("Sports", new String[] { "Sports", "Spor" });
        strings.put("Festival", new String[] { "Festival", "Festival" });
        strings.put("Workshop", new String[] { "Workshop", "At\u00f6lye" });
        strings.put("Seminar", new String[] { "Seminar", "Seminer" });
        strings.put("Other", new String[] { "Other", "Di\u011fer" });
        strings.put("low_stock_standard", new String[] { "Last %d standard", "Son %d standart" });
        strings.put("low_stock_vip", new String[] { "Last %d VIP", "Son %d VIP" });
        strings.put("showcase_next", new String[] { "Next Event", "S\u0131radaki Etkinlik" });
        strings.put("showcase_limited", new String[] { "Limited Quota", "S\u0131n\u0131rl\u0131 Kontenjan" });
        strings.put("showcase_deal", new String[] { "Best Deal", "Avantajl\u0131 Kupon" });
        strings.put("showcase_deal_desc", new String[] { "Apply at checkout", "Sat\u0131n al\u0131rken kullan\u0131n" });
        strings.put("featured_events", new String[] { "Featured Events", "\u00d6ne \u00c7\u0131kan Etkinlikler" });
        strings.put("featured_events_desc", new String[] { "Fast picks from your current filter.",
                "Mevcut filtrenize g\u00f6re h\u0131zl\u0131 se\u00e7imler." });
        strings.put("starting_from", new String[] { "From %s TL", "%s TL'den ba\u015flayan" });
        strings.put("selected_ticket_none", new String[] { "Select a ticket to update class and quantity.",
                "Bilet se\u00e7ince s\u0131n\u0131f ve adet otomatik g\u00fcncellenir." });
        strings.put("selected_ticket_hint", new String[] { "Selected: %s | %s | %s",
                "Se\u00e7ili: %s | %s | %s" });
        strings.put("standard_available", new String[] { "Standard available", "Standart mevcut" });
        strings.put("vip_available", new String[] { "VIP available", "VIP mevcut" });
        strings.put("standard_sold_vip_available", new String[] { "Standard sold out / VIP available",
                "Standart t\u00fckendi / VIP mevcut" });
        strings.put("vip_sold_standard_available", new String[] { "VIP sold out / Standard available",
                "VIP t\u00fckendi / Standart mevcut" });
        strings.put("class_unavailable", new String[] { "Selected class is sold out.",
                "Se\u00e7ili bilet s\u0131n\u0131f\u0131 t\u00fckendi." });

        strings.put("vip_price", new String[] { "VIP Price", "VIP Fiyat" });
        strings.put("vip_stock", new String[] { "VIP Stock", "VIP Stok" });
        strings.put("col_vip_price", new String[] { "VIP Price", "VIP Fiyat\u0131" });
        strings.put("col_vip_stock", new String[] { "VIP Stock", "VIP Sto\u011fu" });

        strings.put("restock_title", new String[] { "Restock Ticket", "Sto\u011fu G\u00fcncelle" });
        strings.put("restock_btn", new String[] { "Restock", "Stok Ekle" });
        strings.put("add_std_stock", new String[] { "Add Std Stock", "Standart Stok Ekle" });
        strings.put("add_vip_stock", new String[] { "Add VIP Stock", "VIP Stok Ekle" });
        strings.put("msg_restocked", new String[] { "Ticket restocked successfully.", "Stok ba\u015far\u0131yla g\u00fcncellendi." });

        strings.put("promo_codes_panel", new String[] { "Promo Codes Manager", "Kupon Y\u00f6neticisi" });
        strings.put("promo_code", new String[] { "Promo Code", "Kupon Kodu" });
        strings.put("promo_percent", new String[] { "Discount (%)", "\u0130ndirim (%)" });
        strings.put("create_promo_btn", new String[] { "Create Promo", "Kupon Olu\u015ftur" });
        strings.put("activate_promo_btn", new String[] { "Activate Selected", "Se\u00e7ili Kuponu Aktif Yap" });
        strings.put("deactivate_promo_btn", new String[] { "Deactivate Selected", "Se\u00e7ili Kuponu Pasif Yap" });
        strings.put("promo_active", new String[] { "Active", "Aktif" });
        strings.put("promo_inactive", new String[] { "Inactive", "Pasif" });
        strings.put("msg_promo_activated", new String[] { "Promo code activated.", "Kupon aktif yap\u0131ld\u0131." });
        strings.put("msg_promo_deactivated", new String[] { "Promo code deactivated.", "Kupon pasif yap\u0131ld\u0131." });
        strings.put("msg_sel_promo", new String[] { "Please select a promo code first.", "L\u00fctfen \u00f6nce bir kupon se\u00e7in." });
        strings.put("reset_demo_btn", new String[] { "Restore Sample Data", "\u00d6rnek Veriyi Yenile" });
        strings.put("msg_demo_reset", new String[] { "Sample data restored successfully.", "\u00d6rnek veri ba\u015far\u0131yla yenilendi." });
        strings.put("project_info_btn", new String[] { "Project Info & Patterns", "Proje Bilgisi ve Patternler" });
        strings.put("project_info_text", new String[] { "HatPass CEN302 E-Ticket Sale Application\n\nArchitecture: UI, service, domain, persistence.\nSingleton: Messages shared language catalog.\nStrategy: StandardPricingStrategy and VipPricingStrategy.\nCommand: PurchaseTicketCommand and CancelTicketCommand.\nDecorator: MealAddOn and FastTrackAddOn.\nProxy: AdminServiceProxy protects admin operations.\nFactory: TableFactory and UiComponents.\nObserver: Swing listeners and StockObserver.\nExtras: VIP tickets, promo codes, receipts, CSV export, sample data restore.", "HatPass CEN302 E-Bilet Sat\u0131\u015f Uygulamas\u0131\n\nMimari: UI, service, domain, persistence.\nSingleton: Messages ortak dil katalo\u011fu.\nStrategy: StandardPricingStrategy ve VipPricingStrategy.\nCommand: PurchaseTicketCommand ve CancelTicketCommand.\nDecorator: MealAddOn ve FastTrackAddOn.\nProxy: AdminServiceProxy y\u00f6netici i\u015flemlerini korur.\nFactory: TableFactory ve UiComponents.\nObserver: Swing listener yap\u0131s\u0131 ve StockObserver.\nEkstralar: VIP bilet, kupon, receipt, CSV export, \u00f6rnek veri yenileme." });
        strings.put("col_promo", new String[] { "Promo Code", "Kupon Kodu" });
        strings.put("col_discount", new String[] { "Discount", "\u0130ndirim" });
        strings.put("err_promo_short", new String[] { "Promo code must be at least 3 characters.", "Kupon kodu en az 3 karakter olmal\u0131d\u0131r." });
        strings.put("err_promo_percent", new String[] { "Percentage must be between 1 and 100.", "Y\u00fczde 1 ile 100 aras\u0131nda olmal\u0131d\u0131r." });
        strings.put("err_promo_exists", new String[] { "Promo code already exists.", "Bu kupon kodu zaten mevcut." });
        strings.put("err_invalid_promo", new String[] { "Invalid or inactive promo code.", "Ge\u00e7ersiz veya aktif olmayan kupon kodu." });
        strings.put("err_class_invalid", new String[] { "Ticket class must be Standard or VIP.",
                "Bilet s\u0131n\u0131f\u0131 Standart veya VIP olmal\u0131d\u0131r." });

        strings.put("ticket_class", new String[] { "Ticket Class", "Bilet S\u0131n\u0131f\u0131" });
        strings.put("standard", new String[] { "Standard", "Standart" });
        strings.put("vip", new String[] { "VIP", "VIP" });
        strings.put("col_class", new String[] { "Class", "S\u0131n\u0131f" });
        strings.put("err_vip_price_zero", new String[] { "VIP Price must be greater than zero.", "VIP Fiyat s\u0131f\u0131rdan b\u00fcy\u00fck olmal\u0131d\u0131r." });
        strings.put("err_vip_price_low", new String[] { "VIP Price cannot be lower than standard price.", "VIP Fiyat standart fiyattan d\u00fc\u015f\u00fck olamaz." });

        strings.put("download_receipt", new String[] { "Receipt", "Bileti \u0130ndir" });
        strings.put("msg_receipt_saved", new String[] { "Receipt saved under project data/receipts folder.", "Bilet proje data/receipts klas\u00f6r\u00fcne kaydedildi." });
        strings.put("receipt_title", new String[] { "ETICKET RECEIPT", "EB\u0130LET B\u0130LET\u0130" });
        strings.put("receipt_ticket_code", new String[] { "Ticket Code", "Bilet Kodu" });
        strings.put("receipt_purchase_date", new String[] { "Purchase Date", "Sat\u0131n Al\u0131m" });
        strings.put("receipt_status", new String[] { "Status", "Durum" });
        strings.put("receipt_activity", new String[] { "Activity", "Etkinlik" });
        strings.put("receipt_venue", new String[] { "Venue", "Mekan" });
        strings.put("receipt_event_date", new String[] { "Event Date", "Etkinlik Tarihi" });
        strings.put("receipt_class", new String[] { "Class", "Bilet S\u0131n\u0131f\u0131" });
        strings.put("receipt_quantity", new String[] { "Quantity", "Adet" });
        strings.put("receipt_promo_code", new String[] { "Promo Code", "Kupon Kodu" });
        strings.put("receipt_discount", new String[] { "Discount", "\u0130ndirim Tutar\u0131" });
        strings.put("receipt_total_paid", new String[] { "TOTAL PAID", "TOPLAM \u00d6DENEN" });
        strings.put("receipt_footer",
                new String[] { "Thank you for choosing us! Enjoy the event!",
                        "Bizi se\u00e7ti\u011finiz i\u00e7in te\u015fekk\u00fcrler! \u0130yi e\u011flenceler!" });
        MessagesExtra.register(strings);
    }

    private Messages() {
    }

    public static Messages instance() {
        return INSTANCE;
    }

    public static void setTurkish(boolean turkish) {
        INSTANCE.turkish = turkish;
    }

    public static boolean isTurkish() {
        return INSTANCE.turkish;
    }

    public static String get(String key) {
        String[] vals = INSTANCE.strings.get(key);
        if (vals == null) {
            return "!" + key + "!";
        }
        return vals[INSTANCE.turkish ? 1 : 0];
    }

    /** Read-only view of the catalog (key to English and Turkish text), used by tests. */
    static Map<String, String[]> catalog() {
        return java.util.Collections.unmodifiableMap(INSTANCE.strings);
    }

    public static String get(String key, Object... args) {
        return String.format(get(key), args);
    }
}
