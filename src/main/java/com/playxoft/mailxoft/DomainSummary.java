package com.playxoft.mailxoft;

import java.time.Instant;

/** A sending domain in a list. */
public class DomainSummary {
  private final String id;
  private final String name;
  private final String purpose;
  private final String status;
  private final Instant createdAt;
  private final Instant lastCheckedAt;
  private final Instant verifiedAt;

  DomainSummary(JsonObject json) {
    this.id = json.string("id");
    this.name = json.string("name");
    this.purpose = json.string("purpose");
    this.status = json.string("status");
    this.createdAt = json.instant("created_at");
    this.lastCheckedAt = json.instant("last_checked_at");
    this.verifiedAt = json.instant("verified_at");
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  /** {@code sending} or {@code broadcast}. */
  public String getPurpose() {
    return purpose;
  }

  /** {@code pending}, {@code verified}, {@code failed} or {@code temporary_failure}. Only verified domains can send. */
  public String getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getLastCheckedAt() {
    return lastCheckedAt;
  }

  public Instant getVerifiedAt() {
    return verifiedAt;
  }
}
