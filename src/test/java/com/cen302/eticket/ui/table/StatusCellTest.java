package com.cen302.eticket.ui.table;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.i18n.Messages;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class StatusCellTest {

  private static EventTicket ticket(int standard, int vip) {
    return new EventTicket(
        1, "Test", "Hall", LocalDateTime.now().plusDays(3), new BigDecimal("100.00"), standard,
        "Concert", new BigDecimal("200.00"), vip);
  }

  private static StatusTone tone(EventTicket ticket, boolean past) {
    return AvailabilityFormatter.availability(ticket, past).tone();
  }

  @AfterEach
  void restoreLanguage() {
    Messages.setTurkish(true);
  }

  @Test
  void toneComesFromStateNotFromTranslatedText() {
    for (boolean turkish : new boolean[] {true, false}) {
      Messages.setTurkish(turkish);
      assertEquals(StatusTone.MUTED, tone(ticket(50, 50), true));
      assertEquals(StatusTone.DANGER, tone(ticket(0, 0), false));
      assertEquals(StatusTone.WARNING, tone(ticket(3, 50), false));
      assertEquals(StatusTone.POSITIVE, tone(ticket(50, 50), false));
      assertEquals(
          StatusTone.DANGER,
          AvailabilityFormatter.availabilityForClass(ticket(50, 0), TicketClass.VIP, false).tone());
      assertEquals(
          StatusTone.DANGER, AvailabilityFormatter.orderStatus(OrderStatus.CANCELLED).tone());
      assertEquals(
          StatusTone.POSITIVE, AvailabilityFormatter.orderStatus(OrderStatus.ACTIVE).tone());
      assertEquals(StatusTone.DANGER, AvailabilityFormatter.promoStatus(false).tone());
    }
  }

  @Test
  void pastEventShowsPastLabel() {
    StatusCell cell = AvailabilityFormatter.availability(ticket(50, 50), true);
    assertEquals(Messages.get("status_past_event"), cell.toString());
  }
}
