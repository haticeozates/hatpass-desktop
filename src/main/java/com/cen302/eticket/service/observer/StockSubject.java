package com.cen302.eticket.service.observer;

public interface StockSubject {
  void attach(StockObserver observer);
  void detach(StockObserver observer);
  void notifyObservers();
}
