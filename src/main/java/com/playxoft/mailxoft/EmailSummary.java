package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** An email in a list. */
public class EmailSummary {
  private final String id;
  private final String from;
  private final List<String> to;
  private final List<String> cc;
  private final List<String> bcc;
  private final List<String> replyTo;
  private final String subject;
  private final String status;
  private final Map<String, String> tags;
  private final boolean isTest;
  private final Instant scheduledAt;
  private final Instant sentAt;
  private final Instant lastEventAt;
  private final Instant createdAt;
  private final EmailError error;
  private final EmailTracking tracking;

  EmailSummary(JsonObject json) {
    this.id = json.string("id");
    this.from = json.string("from");
    this.to = json.strings("to");
    this.cc = json.strings("cc");
    this.bcc = json.strings("bcc");
    this.replyTo = json.strings("reply_to");
    this.subject = json.string("subject");
    this.status = json.string("status");
    this.tags = json.stringMap("tags");
    this.isTest = json.bool("is_test");
    this.scheduledAt = json.instant("scheduled_at");
    this.sentAt = json.instant("sent_at");
    this.lastEventAt = json.instant("last_event_at");
    this.createdAt = json.instant("created_at");
    this.error = json.object("error", EmailError::new);
    this.tracking = json.object("tracking", EmailTracking::new);
  }

  public String getId() {
    return id;
  }

  public String getFrom() {
    return from;
  }

  public List<String> getTo() {
    return to;
  }

  public List<String> getCc() {
    return cc;
  }

  public List<String> getBcc() {
    return bcc;
  }

  public List<String> getReplyTo() {
    return replyTo;
  }

  public String getSubject() {
    return subject;
  }

  /** e.g. {@code queued}, {@code sent}, {@code delivered}, {@code bounced} or {@code canceled}. */
  public String getStatus() {
    return status;
  }

  public Map<String, String> getTags() {
    return tags;
  }

  /** True when it was sent with a test key. */
  public boolean isIsTest() {
    return isTest;
  }

  public Instant getScheduledAt() {
    return scheduledAt;
  }

  public Instant getSentAt() {
    return sentAt;
  }

  public Instant getLastEventAt() {
    return lastEventAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  /** Null unless the email failed. */
  public EmailError getError() {
    return error;
  }

  public EmailTracking getTracking() {
    return tracking;
  }
}
