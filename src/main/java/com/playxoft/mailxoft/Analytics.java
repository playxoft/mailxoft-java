package com.playxoft.mailxoft;

/** Sending numbers ({@code /v1/analytics}). */
public final class Analytics {
  private final Transport http;

  Analytics(Transport http) {
    this.http = http;
  }

  /** The numbers of the last 30 UTC days. */
  public AnalyticsResponse get() {
    return get(AnalyticsOptions.builder().build());
  }

  /**
   * Sent, delivered, bounced and complained recipients, and opens and clicks (unique and total)
   * with rates, for a range of UTC days (at most 90). {@code GET /v1/analytics}.
   */
  public AnalyticsResponse get(AnalyticsOptions options) {
    return http.send(Transport.get("/analytics", AnalyticsResponse::new).query(options.query));
  }
}
