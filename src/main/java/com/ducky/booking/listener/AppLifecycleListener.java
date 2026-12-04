package com.ducky.booking.listener;

import com.ducky.booking.config.*;
import com.ducky.booking.controller.BaseServlet;
import jakarta.servlet.*;
import java.util.concurrent.*;

public final class AppLifecycleListener implements ServletContextListener {
  private AppContext app;
  private ScheduledExecutorService scheduler;

  @Override
  public void contextInitialized(ServletContextEvent event) {
    ServletContext context = event.getServletContext();
    AppConfig config = new AppConfig();
    app = new AppContext(config);
    context.setAttribute(BaseServlet.APP_ATTRIBUTE, app);
    context.setAttribute("demoEnabled", config.demoEnabled());
    context.setAttribute("assetVersion", Long.toString(System.currentTimeMillis()));
    SessionCookieConfig cookies = context.getSessionCookieConfig();
    cookies.setHttpOnly(true);
    cookies.setSecure(config.secureCookies());
    cookies.setAttribute("SameSite", "Lax");
    if (!new DatabaseConnection(config).configured()) return;
    try {
      app.seedCourts();
      app.bootstrapAdmin();
    } catch (RuntimeException exception) {
      context.log(
          "Startup data unavailable; check database configuration and schema ("
              + exception.getClass().getSimpleName()
              + ").");
    }
    scheduler =
        Executors.newSingleThreadScheduledExecutor(
            r -> {
              Thread thread = new Thread(r, "ducky-expiration");
              thread.setDaemon(true);
              return thread;
            });
    scheduler.scheduleWithFixedDelay(
        () -> {
          try {
            app.cleanup();
          } catch (RuntimeException exception) {
            context.log(
                "Expiration cleanup unavailable; request-time expiry checks remain active ("
                    + exception.getClass().getSimpleName()
                    + ").");
          }
        },
        30,
        30,
        TimeUnit.SECONDS);
  }

  @Override
  public void contextDestroyed(ServletContextEvent event) {
    if (scheduler != null) scheduler.shutdownNow();
    if (app != null) app.close();
    event.getServletContext().removeAttribute(BaseServlet.APP_ATTRIBUTE);
  }
}
