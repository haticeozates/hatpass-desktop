package com.cen302.eticket.persistence;

import com.cen302.eticket.domain.DiscountCode;
import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class StoreData implements Serializable {
  private static final long serialVersionUID = 1L;

  private int nextUserId = 1;
  private int nextTicketId = 1;
  private int nextOrderId = 1;
  private List<User> users = new ArrayList<>();
  private List<EventTicket> tickets = new ArrayList<>();
  private List<TicketOrder> orders = new ArrayList<>();
  private List<DiscountCode> discountCodes = new ArrayList<>();

  public int nextUserId() {
    return nextUserId++;
  }

  public int nextTicketId() {
    return nextTicketId++;
  }

  public int nextOrderId() {
    return nextOrderId++;
  }

  public List<User> getUsers() {
    if (users == null) {
      users = new ArrayList<>();
    }
    return users;
  }

  public List<EventTicket> getTickets() {
    if (tickets == null) {
      tickets = new ArrayList<>();
    }
    return tickets;
  }

  public List<TicketOrder> getOrders() {
    if (orders == null) {
      orders = new ArrayList<>();
    }
    return orders;
  }

  public List<DiscountCode> getDiscountCodes() {
    if (discountCodes == null) {
      discountCodes = new ArrayList<>();
    }
    return discountCodes;
  }
}
