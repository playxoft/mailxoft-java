package com.playxoft.mailxoft;

import java.time.Instant;

/** A list of contacts that broadcasts go to. */
public final class Audience {
  private final String id;
  private final String name;
  private final String description;
  private final int contactCount;
  private final int subscribedCount;
  private final Instant createdAt;
  private final Instant updatedAt;

  Audience(JsonObject json) {
    this.id = json.string("id");
    this.name = json.string("name");
    this.description = json.string("description");
    this.contactCount = json.integer("contact_count");
    this.subscribedCount = json.integer("subscribed_count");
    this.createdAt = json.instant("created_at");
    this.updatedAt = json.instant("updated_at");
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public int getContactCount() {
    return contactCount;
  }

  /** Contacts subscribed to the audience and to the workspace. */
  public int getSubscribedCount() {
    return subscribedCount;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
