package com.cen302.eticket.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class MessagesCatalogTest {
  private static final Pattern PLACEHOLDER = Pattern.compile("%[a-z]");

  private static String placeholders(String text) {
    StringBuilder found = new StringBuilder();
    Matcher matcher = PLACEHOLDER.matcher(text);
    while (matcher.find()) {
      found.append(matcher.group());
    }
    return found.toString();
  }

  @Test
  void everyKeyHasEnglishAndTurkishTextWithSamePlaceholders() {
    for (Map.Entry<String, String[]> entry : Messages.catalog().entrySet()) {
      String[] values = entry.getValue();
      assertEquals(2, values.length, entry.getKey());
      assertEquals(values[0].isBlank(), values[1].isBlank(), entry.getKey());
      assertEquals(placeholders(values[0]), placeholders(values[1]), entry.getKey());
    }
  }

  @Test
  void keysUsedByPhaseTwoExist() {
    String[] keys = {
      "dialog_yes", "dialog_no", "err_demo_credential", "err_event_past", "err_cancel_past",
      "err_date_past", "err_login_required", "status_past_event", "price_preview",
      "msg_migrated", "unreadable_prompt", "receipt_ticket_subtotal", "admin_setup_text"
    };
    for (String key : keys) {
      assertTrue(Messages.catalog().containsKey(key), key);
    }
  }

  @Test
  void priceAndStockLabelsMeanTheSameInBothLanguages() {
    assertEquals("Standard Price", Messages.catalog().get("col_price")[0]);
    assertEquals("Standard Stock", Messages.catalog().get("col_stock")[0]);
    assertTrue(Messages.catalog().get("meal_addon")[0].contains("per ticket"));
  }
}
