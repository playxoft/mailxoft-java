package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** A URL that gets events. */
public class WebhookEndpoint {
  private final String id;
  private final String url;
  private final String description;
  private final List<String> events;
  private final boolean enabled;
  private final int consecutiveFailures;
  private final Instant lastSuccessAt;
  private final Instant lastFailureAt;
  private final Instant disabledAt;
  private final Instant createdAt;
  private final Instant updatedAt;

  WebhookEndpoint(JsonObject json) {
    this.id = json.string("id");
    this.url = json.string("url");
    this.description = json.string("description");
    this.events = json.strings("events");
    this.enabled = json.bool("enabled");
    this.consecutiveFailures = json.integer("consecutive_failures");
    this.lastSuccessAt = json.instant("last_success_at");
    this.lastFailureAt = json.instant("last_failure_at");
    this.disabledAt = json.instant("disabled_at");
    this.createdAt = json.instant("created_at");
    this.updatedAt = json.instant("updated_at");
  }

  public String getId() {
    return id;
  }

  public String getUrl() {
    return url;
  }

  public String getDescription() {
    return description;
  }

  public List<String> getEvents() {
    return events;
  }

  /** False when turned off, by you or after too many failed deliveries. */
  public boolean isEnabled() {
    return enabled;
  }

  public int getConsecutiveFailures() {
    return consecutiveFailures;
  }

  public Instant getLastSuccessAt() {
    return lastSuccessAt;
  }

  public Instant getLastFailureAt() {
    return lastFailureAt;
  }

  public Instant getDisabledAt() {
    return disabledAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
