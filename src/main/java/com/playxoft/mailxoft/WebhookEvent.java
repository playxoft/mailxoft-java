package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.Map;

/**
 * A verified webhook payload. Check {@link #getType()}, then read the typed data:
 * {@link #getEmailData()} for the {@code email.*} events about sent emails,
 * {@link #getReceivedData()} for {@code email.received} and {@link #getUnsubscribedData()} for
 * {@code contact.unsubscribed}.
 */
public final class WebhookEvent {
  public static final String EMAIL_SENT = "email.sent";
  public static final String EMAIL_DELIVERED = "email.delivered";
  public static final String EMAIL_BOUNCED = "email.bounced";
  public static final String EMAIL_COMPLAINED = "email.complained";
  public static final String EMAIL_OPENED = "email.opened";
  public static final String EMAIL_CLICKED = "email.clicked";
  public static final String EMAIL_RECEIVED = "email.received";
  public static final String CONTACT_UNSUBSCRIBED = "contact.unsubscribed";

  private final String id;
  private final String type;
  private final Instant createdAt;
  private final Map<String, Object> data;
  private final EmailWebhookData emailData;
  private final EmailReceivedWebhookData receivedData;
  private final ContactUnsubscribedWebhookData unsubscribedData;

  WebhookEvent(JsonObject json) {
    this.id = json.string("id");
    this.type = json.string("type");
    this.createdAt = json.instant("created_at");
    this.data = json.objectMap("data");
    JsonObject raw = json.object("data", o -> o);
    boolean email = type != null && type.startsWith("email.");
    this.receivedData = EMAIL_RECEIVED.equals(type) && raw != null ? new EmailReceivedWebhookData(raw) : null;
    this.unsubscribedData = CONTACT_UNSUBSCRIBED.equals(type) && raw != null ? new ContactUnsubscribedWebhookData(raw) : null;
    this.emailData = email && !EMAIL_RECEIVED.equals(type) && raw != null ? new EmailWebhookData(raw) : null;
  }

  /** The event ID. It stays the same on retries and replays: use it to drop duplicates. */
  public String getId() {
    return id;
  }

  /** The event type, e.g. {@link #EMAIL_BOUNCED}. */
  public String getType() {
    return type;
  }

  /** When the event happened. */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /** The raw data object, as parsed JSON. */
  public Map<String, Object> getData() {
    return data;
  }

  /** The data of the {@code email.*} events about sent emails, else null. */
  public EmailWebhookData getEmailData() {
    return emailData;
  }

  /** The data of {@code email.received}, else null. */
  public EmailReceivedWebhookData getReceivedData() {
    return receivedData;
  }

  /** The data of {@code contact.unsubscribed}, else null. */
  public ContactUnsubscribedWebhookData getUnsubscribedData() {
    return unsubscribedData;
  }
}
