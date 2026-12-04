package com.ducky.booking.job;

import com.ducky.booking.service.BookingService;

public final class BookingExpirationJob implements Runnable {
  private final BookingService service;

  public BookingExpirationJob(BookingService service) {
    this.service = service;
  }

  public void run() {
    service.cleanup();
  }
}
