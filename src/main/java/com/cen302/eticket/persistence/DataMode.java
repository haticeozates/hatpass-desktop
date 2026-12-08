package com.cen302.eticket.persistence;

/** Whether the application runs on real data or on an explicitly requested demo data set. */
public enum DataMode {
  /** Normal use: no fixed accounts, no automatic sample data. */
  NORMAL,
  /** Demo use: sample catalog and the fixed demo accounts, in a separate data folder. */
  DEMO
}
