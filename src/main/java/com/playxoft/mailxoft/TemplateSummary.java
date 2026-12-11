package com.playxoft.mailxoft;

import java.time.Instant;

/** A template in a list. */
public class TemplateSummary {
  private final String id;
  private final String name;
  private final String slug;
  private final String description;
  private final String subject;
  private final int version;
  private final Instant createdAt;
  private final Instant updatedAt;

  TemplateSummary(JsonObject json) {
    this.id = json.string("id");
    this.name = json.string("name");
    this.slug = json.string("slug");
    this.description = json.string("description");
    this.subject = json.string("subject");
    this.version = json.integer("version");
    this.createdAt = json.instant("created_at");
    this.updatedAt = json.instant("updated_at");
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  /** What you send with: {@code template(slug)} on a send. */
  public String getSlug() {
    return slug;
  }

  public String getDescription() {
    return description;
  }

  public String getSubject() {
    return subject;
  }

  /** The current version. Every content change adds one. */
  public int getVersion() {
    return version;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
