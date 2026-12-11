package com.playxoft.mailxoft;

import java.time.Instant;

/** The answer of a reschedule. */
public final class UpdateEmailResponse {
  private final String id;
  private final String status;
  private final Instant scheduledAt;

  UpdateEmailResponse(JsonObject json) {
    this.id = json.string("id");
    this.status = json.string("status");
    this.scheduledAt = json.instant("scheduled_at");
  }

  public String getId() {
    return id;
  }

  public String getStatus() {
    return status;
  }

  public Instant getScheduledAt() {
    return scheduledAt;
  }
}
