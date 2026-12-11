package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** A broadcast in a list. */
public class BroadcastSummary {
  private final String id;
  private final String name;
  private final String status;
  private final String audienceId;
  private final String templateId;
  private final String from;
  private final List<String> replyTo;
  private final String subject;
  private final Tracking tracking;
  private final int recipients;
  private final Instant scheduledAt;
  private final Instant startedAt;
  private final Instant completedAt;
  private final String error;
  private final Instant createdAt;
  private final Instant updatedAt;

  BroadcastSummary(JsonObject json) {
    this.id = json.string("id");
    this.name = json.string("name");
    this.status = json.string("status");
    this.audienceId = json.string("audience_id");
    this.templateId = json.string("template_id");
    this.from = json.string("from");
    this.replyTo = json.strings("reply_to");
    this.subject = json.string("subject");
    this.tracking = json.object("tracking", Tracking::new);
    this.recipients = json.integer("recipients");
    this.scheduledAt = json.instant("scheduled_at");
    this.startedAt = json.instant("started_at");
    this.completedAt = json.instant("completed_at");
    this.error = json.string("error");
    this.createdAt = json.instant("created_at");
    this.updatedAt = json.instant("updated_at");
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  /** {@code draft}, {@code scheduled}, {@code sending}, {@code paused}, {@code sent}, {@code canceled} or {@code failed}. */
  public String getStatus() {
    return status;
  }

  public String getAudienceId() {
    return audienceId;
  }

  public String getTemplateId() {
    return templateId;
  }

  /** Empty until set. */
  public String getFrom() {
    return from;
  }

  public List<String> getReplyTo() {
    return replyTo;
  }

  public String getSubject() {
    return subject;
  }

  public Tracking getTracking() {
    return tracking;
  }

  /** Contacts it goes to: an estimate until sending starts. */
  public int getRecipients() {
    return recipients;
  }

  public Instant getScheduledAt() {
    return scheduledAt;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public Instant getCompletedAt() {
    return completedAt;
  }

  public String getError() {
    return error;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  /** Whether opens and clicks are tracked. */
  public static final class Tracking {
    private final boolean opens;
    private final boolean clicks;

    Tracking(JsonObject json) {
      this.opens = json.bool("opens");
      this.clicks = json.bool("clicks");
    }

    public boolean isOpens() {
      return opens;
    }

    public boolean isClicks() {
      return clicks;
    }
  }
}
