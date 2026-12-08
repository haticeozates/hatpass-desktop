package com.cen302.eticket.service.command;

public interface Command<T> {
  T execute();
}
