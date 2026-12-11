package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** One email with its body, recipients and events. */
public final class EmailDetail extends EmailSummary {
  private final String html;
  private final String text;
  private final Map<String, String> headers;
  private final List<Attachment> attachments;
  private final List<Recipient> recipients;
  private final List<Event> events;

  EmailDetail(JsonObject json) {
    super(json);
    this.html = json.string("html");
    this.text = json.string("text");
    this.headers = json.stringMap("headers");
    this.attachments = json.list("attachments", Attachment::new);
    this.recipients = json.list("recipients", Recipient::new);
    this.events = json.list("events", Event::new);
  }

  public String getHtml() {
    return html;
  }

  public String getText() {
    return text;
  }

  public Map<String, String> getHeaders() {
    return headers;
  }

  public List<Attachment> getAttachments() {
    return attachments;
  }

  public List<Recipient> getRecipients() {
    return recipients;
  }

  /** Oldest first. */
  public List<Event> getEvents() {
    return events;
  }

  /** A file sent with the email. */
  public static final class Attachment {
    private final String filename;
    private final String contentType;
    private final long size;

    Attachment(JsonObject json) {
      this.filename = json.string("filename");
      this.contentType = json.string("content_type");
      this.size = json.longValue("size");
    }

    public String getFilename() {
      return filename;
    }

    public String getContentType() {
      return contentType;
    }

    public long getSize() {
      return size;
    }
  }

  /** One address of the email and its status. */
  public static final class Recipient {
    private final String email;
    private final String type;
    private final String status;

    Recipient(JsonObject json) {
      this.email = json.string("email");
      this.type = json.string("type");
      this.status = json.string("status");
    }

    public String getEmail() {
      return email;
    }

    /** {@code to}, {@code cc} or {@code bcc}. */
    public String getType() {
      return type;
    }

    public String getStatus() {
      return status;
    }
  }

  /** One step in the email's timeline. */
  public static final class Event {
    private final String id;
    private final String type;
    private final String recipient;
    private final Map<String, Object> data;
    private final Instant occurredAt;

    Event(JsonObject json) {
      this.id = json.string("id");
      this.type = json.string("type");
      this.recipient = json.string("recipient");
      this.data = json.objectMap("data");
      this.occurredAt = json.instant("occurred_at");
    }

    public String getId() {
      return id;
    }

    /** e.g. {@code delivered}, {@code opened} or {@code clicked}. */
    public String getType() {
      return type;
    }

    public String getRecipient() {
      return recipient;
    }

    /** Extra details as parsed JSON, or null. */
    public Map<String, Object> getData() {
      return data;
    }

    public Instant getOccurredAt() {
      return occurredAt;
    }
  }
}
