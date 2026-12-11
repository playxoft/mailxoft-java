package com.playxoft.mailxoft;

import java.time.Instant;

/** An address the workspace never sends to. */
public final class Suppression {
  private final String id;
  private final String email;
  private final String reason;
  private final String emailId;
  private final String note;
  private final Instant createdAt;

  Suppression(JsonObject json) {
    this.id = json.string("id");
    this.email = json.string("email");
    this.reason = json.string("reason");
    this.emailId = json.string("email_id");
    this.note = json.string("note");
    this.createdAt = json.instant("created_at");
  }

  public String getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  /** {@code hard_bounce}, {@code complaint}, {@code unsubscribe} or {@code manual}. */
  public String getReason() {
    return reason;
  }

  /** The email that bounced or got the complaint, when known. */
  public String getEmailId() {
    return emailId;
  }

  public String getNote() {
    return note;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
