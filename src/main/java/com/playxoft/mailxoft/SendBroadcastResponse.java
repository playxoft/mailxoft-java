package com.playxoft.mailxoft;

import java.time.Instant;

/** The answer of a broadcast send or schedule. */
public final class SendBroadcastResponse {
  private final String id;
  private final String status;
  private final Instant scheduledAt;
  private final int recipients;

  SendBroadcastResponse(JsonObject json) {
    this.id = json.string("id");
    this.status = json.string("status");
    this.scheduledAt = json.instant("scheduled_at");
    this.recipients = json.integer("recipients");
  }

  public String getId() {
    return id;
  }

  /** {@code sending} or {@code scheduled}. */
  public String getStatus() {
    return status;
  }

  public Instant getScheduledAt() {
    return scheduledAt;
  }

  public int getRecipients() {
    return recipients;
  }
}
