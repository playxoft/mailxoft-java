package com.playxoft.mailxoft;

import java.time.Instant;

/** One event sent (or to be sent) to an endpoint. */
public class WebhookDelivery {
  private final String id;
  private final String endpointId;
  private final String eventId;
  private final String eventType;
  private final String status;
  private final int attempts;
  private final Integer responseStatus;
  private final String error;
  private final Integer durationMs;
  private final Instant nextAttemptAt;
  private final Instant lastAttemptAt;
  private final Instant deliveredAt;
  private final Instant createdAt;

  WebhookDelivery(JsonObject json) {
    this.id = json.string("id");
    this.endpointId = json.string("endpoint_id");
    this.eventId = json.string("event_id");
    this.eventType = json.string("event_type");
    this.status = json.string("status");
    this.attempts = json.integer("attempts");
    this.responseStatus = json.integerOrNull("response_status");
    this.error = json.string("error");
    this.durationMs = json.integerOrNull("duration_ms");
    this.nextAttemptAt = json.instant("next_attempt_at");
    this.lastAttemptAt = json.instant("last_attempt_at");
    this.deliveredAt = json.instant("delivered_at");
    this.createdAt = json.instant("created_at");
  }

  public String getId() {
    return id;
  }

  public String getEndpointId() {
    return endpointId;
  }

  /** The id of the event in the payload. A retry keeps it. */
  public String getEventId() {
    return eventId;
  }

  public String getEventType() {
    return eventType;
  }

  /** {@code pending}, {@code succeeded} or {@code failed}. */
  public String getStatus() {
    return status;
  }

  public int getAttempts() {
    return attempts;
  }

  public Integer getResponseStatus() {
    return responseStatus;
  }

  public String getError() {
    return error;
  }

  public Integer getDurationMs() {
    return durationMs;
  }

  public Instant getNextAttemptAt() {
    return nextAttemptAt;
  }

  public Instant getLastAttemptAt() {
    return lastAttemptAt;
  }

  public Instant getDeliveredAt() {
    return deliveredAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
