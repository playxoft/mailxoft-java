package com.playxoft.mailxoft;

import java.time.Instant;

/** An address that receives email. */
public final class InboundAddress {
  private final String id;
  private final String address;
  private final String domain;
  private final String description;
  private final String forwardTo;
  private final boolean forwardToConfirmed;
  private final boolean enabled;
  private final Instant createdAt;
  private final Instant updatedAt;

  InboundAddress(JsonObject json) {
    this.id = json.string("id");
    this.address = json.string("address");
    this.domain = json.string("domain");
    this.description = json.string("description");
    this.forwardTo = json.string("forward_to");
    this.forwardToConfirmed = json.bool("forward_to_confirmed");
    this.enabled = json.bool("enabled");
    this.createdAt = json.instant("created_at");
    this.updatedAt = json.instant("updated_at");
  }

  public String getId() {
    return id;
  }

  /** e.g. support@inbound.example.com, or *@inbound.example.com. */
  public String getAddress() {
    return address;
  }

  public String getDomain() {
    return domain;
  }

  public String getDescription() {
    return description;
  }

  public String getForwardTo() {
    return forwardTo;
  }

  /** True once the owner of the forwarding address confirmed it. */
  public boolean isForwardToConfirmed() {
    return forwardToConfirmed;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
