package com.cen302.eticket.persistence;

import java.io.ObjectInputFilter;
import java.util.Set;

/**
 * Allow-list for reading the data file. Only the application's own data classes and the
 * few JDK types they contain may be deserialized; everything else is rejected.
 */
final class StoreFilter implements ObjectInputFilter {
  static final long MAX_BYTES = 64L * 1024 * 1024;
  static final long MAX_REFERENCES = 2_000_000;
  static final long MAX_DEPTH = 20;
  static final long MAX_ARRAY_LENGTH = 1_000_000;

  private static final Set<String> JDK_CLASSES =
      Set.of(
          "java.lang.String",
          "java.lang.Enum",
          "java.lang.Number",
          "java.lang.Integer",
          "java.lang.Long",
          "java.lang.Boolean",
          "java.math.BigDecimal",
          "java.math.BigInteger",
          "java.util.ArrayList",
          "java.util.CollSer",
          "java.util.ImmutableCollections$ListN",
          "java.util.ImmutableCollections$List12",
          "java.time.Ser",
          "java.time.LocalDateTime",
          "java.time.LocalDate",
          "java.time.LocalTime");

  private static final Set<String> APP_CLASSES =
      Set.of(
          "com.cen302.eticket.persistence.StoreData",
          "com.cen302.eticket.domain.User",
          "com.cen302.eticket.domain.Role",
          "com.cen302.eticket.domain.EventTicket",
          "com.cen302.eticket.domain.TicketOrder",
          "com.cen302.eticket.domain.OrderStatus",
          "com.cen302.eticket.domain.TicketClass",
          "com.cen302.eticket.domain.DiscountCode");

  @Override
  public Status checkInput(FilterInfo info) {
    if (info.depth() > MAX_DEPTH
        || info.references() > MAX_REFERENCES
        || info.streamBytes() > MAX_BYTES
        || info.arrayLength() > MAX_ARRAY_LENGTH) {
      return Status.REJECTED;
    }
    Class<?> type = info.serialClass();
    if (type == null) {
      return Status.UNDECIDED;
    }
    boolean array = type.isArray();
    while (type.isArray()) {
      type = type.getComponentType();
    }
    if (type.isPrimitive()) {
      return Status.ALLOWED;
    }
    // Object[] is used inside JDK collections; every element is still checked on its own.
    if (array && type == Object.class) {
      return Status.ALLOWED;
    }
    String name = type.getName();
    return JDK_CLASSES.contains(name) || APP_CLASSES.contains(name)
        ? Status.ALLOWED
        : Status.REJECTED;
  }
}
