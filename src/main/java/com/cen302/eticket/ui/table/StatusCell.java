package com.cen302.eticket.ui.table;

/** Table cell holding a status: the tone drives the colours, the text is only displayed. */
public record StatusCell(StatusTone tone, String text) {
  @Override
  public String toString() {
    return text;
  }
}
