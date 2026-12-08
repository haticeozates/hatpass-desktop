package com.cen302.eticket.persistence;

import com.cen302.eticket.domain.DiscountCode;
import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.security.PasswordHasher;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Builds the demo data set. Used only in {@link DataMode#DEMO}. Event dates are placed
 * relative to the day the demo data is created, so the catalog never starts in the past.
 */
final class DemoDataSeeder {
  private DemoDataSeeder() {}

  static StoreData seedData(Clock clock) {
    StoreData seed = new StoreData();
    seed.getUsers()
        .add(new User(seed.nextUserId(), DemoAccounts.ADMIN_USERNAME,
            PasswordHasher.hash(DemoAccounts.ADMIN_PASSWORD), Role.ADMIN));
    seed.getUsers()
        .add(new User(seed.nextUserId(), DemoAccounts.USER_USERNAME,
            PasswordHasher.hash(DemoAccounts.USER_PASSWORD), Role.USER));
    ensureDemoTickets(seed, LocalDate.now(clock));
    ensureDemoPromoCodes(seed);
    return seed;
  }

  private static LocalDateTime day(LocalDate start, int days, int hour, int minute) {
    return LocalDateTime.of(start.plusDays(days), LocalTime.of(hour, minute));
  }

  static void ensureDemoTickets(StoreData data, LocalDate start) {
    addTicket(
        data, "Rock Festival", "Istanbul Arena", day(start, 7, 20, 0),
        "450.00", 120, "Concert", "900.00", 30);
    addTicket(
        data, "Java Conference", "Tech Campus", day(start, 14, 10, 0),
        "300.00", 80, "Conference", "600.00", 15);
    addTicket(
        data, "Theatre Night", "City Stage", day(start, 31, 19, 30),
        "180.00", 60, "Theater", "350.00", 10);
    addTicket(
        data, "Classical Music Gala", "Opera Hall", day(start, 41, 21, 0),
        "260.00", 45, "Concert", "500.00", 20);
    addTicket(
        data, "AI Workshop", "Innovation Center", day(start, 47, 13, 30),
        "520.00", 35, "Workshop", "1000.00", 10);
    addTicket(
        data, "Indie Night", "Kadikoy Live", day(start, 21, 21, 0),
        "220.00", 3, "Concert", "420.00", 1);
    addTicket(
        data, "Jazz Evening", "Blue Note Hall", day(start, 24, 20, 30),
        "280.00", 28, "Concert", "520.00", 6);
    addTicket(
        data, "Pop Star Live", "Bosphorus Arena", day(start, 61, 21, 0),
        "650.00", 2, "Concert", "1250.00", 0);
    addTicket(
        data, "Electronic Sunset", "Open Air Park", day(start, 74, 19, 0),
        "390.00", 70, "Festival", "750.00", 12);
    addTicket(
        data, "Hamlet Modern", "Black Box Theatre", day(start, 27, 20, 0),
        "210.00", 18, "Theater", "380.00", 4);
    addTicket(
        data, "Comedy Club Special", "Laugh Stage", day(start, 34, 21, 30),
        "160.00", 3, "Theater", "290.00", 1);
    addTicket(
        data, "Children's Theatre", "Family Stage", day(start, 38, 14, 0),
        "120.00", 25, "Theater", "220.00", 5);
    addTicket(
        data, "Cybersecurity Summit", "SecureTech Center", day(start, 50, 9, 30),
        "700.00", 40, "Conference", "1300.00", 8);
    addTicket(
        data, "Startup Expo", "Expo Center", day(start, 54, 10, 0),
        "340.00", 55, "Conference", "680.00", 12);
    addTicket(
        data, "Data Science Bootcamp", "Lab 302", day(start, 63, 10, 0),
        "480.00", 3, "Workshop", "900.00", 2);
    addTicket(
        data, "Basketball Finals", "City Sports Hall", day(start, 29, 19, 45),
        "320.00", 50, "Sports", "700.00", 10);
    addTicket(
        data, "Volleyball Derby", "Metro Arena", day(start, 36, 18, 30),
        "190.00", 2, "Sports", "360.00", 2);
    addTicket(
        data, "City Marathon Expo", "Seaside Route", day(start, 69, 8, 0),
        "90.00", 90, "Sports", "150.00", 0);
    addTicket(
        data, "Food Festival", "Harbor Square", day(start, 78, 12, 0),
        "140.00", 120, "Festival", "260.00", 15);
    addTicket(
        data, "Film Festival Premiere", "Grand Cinema", day(start, 82, 20, 30),
        "240.00", 3, "Festival", "480.00", 1);
    addTicket(
        data, "Book Fair Opening", "Culture Center", day(start, 94, 11, 0),
        "80.00", 75, "Festival", "150.00", 0);
    addTicket(
        data, "UI UX Design Lab", "Design Studio", day(start, 101, 13, 0),
        "360.00", 12, "Workshop", "650.00", 3);
    addTicket(
        data, "Game Development Jam", "Pixel Hub", day(start, 108, 10, 30),
        "300.00", 25, "Workshop", "560.00", 5);
    addTicket(
        data, "Photography Masterclass", "Lens Studio", day(start, 115, 15, 0),
        "260.00", 3, "Workshop", "480.00", 0);
    addTicket(
        data, "Museum Night Tour", "Modern Museum", day(start, 123, 22, 0),
        "130.00", 22, "Other", "240.00", 4);
  }

  static void ensureDemoPromoCodes(StoreData data) {
    addPromo(data, "SAVE20", "20.00");
    addPromo(data, "WELCOME10", "10.00");
    addPromo(data, "STUDENT30", "30.00");
    addPromo(data, "FINAL15", "15.00");
    addPromo(data, "VIP25", "25.00");
    addPromo(data, "LASTMINUTE", "35.00");
  }

  private static void addTicket(
      StoreData data,
      String activityName,
      String venue,
      LocalDateTime eventTime,
      String price,
      int stock,
      String category,
      String vipPrice,
      int vipStock) {
    boolean exists =
        data.getTickets().stream()
            .anyMatch(ticket -> ticket.getActivityName().equalsIgnoreCase(activityName));
    if (!exists) {
      data.getTickets()
          .add(
              new EventTicket(
                  data.nextTicketId(),
                  activityName,
                  venue,
                  eventTime,
                  new BigDecimal(price),
                  stock,
                  category,
                  new BigDecimal(vipPrice),
                  vipStock));
    }
  }

  private static void addPromo(StoreData data, String code, String percentage) {
    boolean exists =
        data.getDiscountCodes().stream()
            .anyMatch(discountCode -> discountCode.getCode().equalsIgnoreCase(code));
    if (!exists) {
      data.getDiscountCodes().add(new DiscountCode(code, new BigDecimal(percentage)));
    }
  }
}
