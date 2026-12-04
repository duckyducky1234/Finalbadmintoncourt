package com.ducky.booking.job;

import com.ducky.booking.service.TopUpService;

public final class TopUpCleanupJob implements Runnable {
  private final TopUpService service;

  public TopUpCleanupJob(TopUpService service) {
    this.service = service;
  }

  public void run() {
    service.cleanup();
  }
}
