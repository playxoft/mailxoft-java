package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.Map;

/** A person broadcasts can go to. */
public class Contact {
  private final String id;
  private final String email;
  private final String firstName;
  private final String lastName;
  private final Map<String, String> fields;
  private final boolean subscribed;
  private final Instant unsubscribedAt;
  private final Instant createdAt;
  private final Instant updatedAt;

  Contact(JsonObject json) {
    this.id = json.string("id");
    this.email = json.string("email");
    this.firstName = json.string("first_name");
    this.lastName = json.string("last_name");
    this.fields = json.stringMap("fields");
    this.subscribed = json.bool("subscribed");
    this.unsubscribedAt = json.instant("unsubscribed_at");
    this.createdAt = json.instant("created_at");
    this.updatedAt = json.instant("updated_at");
  }

  public String getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  /** Custom fields, usable as {{variables}} in broadcasts. */
  public Map<String, String> getFields() {
    return fields;
  }

  /** False after an unsubscribe from every email of the workspace. */
  public boolean isSubscribed() {
    return subscribed;
  }

  public Instant getUnsubscribedAt() {
    return unsubscribedAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
