package com.playxoft.mailxoft;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An email to send. Send HTML and/or text, or a template with variables. Addresses are {@code you@example.com} or {@code Name <you@example.com>}. */
public final class SendEmailOptions {
  final Map<String, Object> body;

  private SendEmailOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link SendEmailOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** The sender, on a verified domain, e.g. {@code Acme <hello@example.com>}. */
    public Builder from(String from) {
      Fields.put(body, "from", from);
      return this;
    }

    /** The recipients. */
    public Builder to(String... to) {
      Fields.put(body, "to", Fields.list(to));
      return this;
    }

    /** The recipients. */
    public Builder to(List<String> to) {
      Fields.put(body, "to", Fields.list(to));
      return this;
    }

    public Builder cc(String... cc) {
      Fields.put(body, "cc", Fields.list(cc));
      return this;
    }

    public Builder cc(List<String> cc) {
      Fields.put(body, "cc", Fields.list(cc));
      return this;
    }

    public Builder bcc(String... bcc) {
      Fields.put(body, "bcc", Fields.list(bcc));
      return this;
    }

    public Builder bcc(List<String> bcc) {
      Fields.put(body, "bcc", Fields.list(bcc));
      return this;
    }

    public Builder replyTo(String... replyTo) {
      Fields.put(body, "reply_to", Fields.list(replyTo));
      return this;
    }

    public Builder replyTo(List<String> replyTo) {
      Fields.put(body, "reply_to", Fields.list(replyTo));
      return this;
    }

    /** Required unless you send a template. With a template, it replaces the template's subject. */
    public Builder subject(String subject) {
      Fields.put(body, "subject", subject);
      return this;
    }

    public Builder html(String html) {
      Fields.put(body, "html", html);
      return this;
    }

    public Builder text(String text) {
      Fields.put(body, "text", text);
      return this;
    }

    /** The slug of a saved template, e.g. {@code password-reset}. Send it instead of HTML and text. */
    public Builder template(String template) {
      Fields.put(body, "template", template);
      return this;
    }

    /** Values for the template. Missing ones render as empty text. */
    public Builder variables(Map<String, ?> variables) {
      Fields.put(body, "variables", variables == null ? null : new LinkedHashMap<String, Object>(variables));
      return this;
    }

    /** Adds one template value. */
    public Builder variable(String name, Object value) {
      Fields.putEntry(body, "variables", name, value);
      return this;
    }

    /** Files to send: up to 20, at most 25 MB in total. */
    public Builder attachments(List<Attachment> attachments) {
      if (attachments == null) {
        body.remove("attachments");
        return this;
      }
      List<Object> list = new ArrayList<>();
      for (Attachment attachment : attachments) {
        list.add(attachment.toJson());
      }
      body.put("attachments", list);
      return this;
    }

    /** Adds one file. */
    @SuppressWarnings("unchecked") // Only this builder puts lists in this field.
    public Builder attachment(Attachment attachment) {
      Object current = body.get("attachments");
      List<Object> list = current instanceof List ? new ArrayList<>((List<Object>) current) : new ArrayList<>();
      list.add(attachment.toJson());
      body.put("attachments", list);
      return this;
    }

    /** Extra email headers. */
    public Builder headers(Map<String, String> headers) {
      Fields.put(body, "headers", headers == null ? null : new LinkedHashMap<String, Object>(headers));
      return this;
    }

    /** Adds one email header. */
    public Builder header(String name, String value) {
      Fields.putEntry(body, "headers", name, value);
      return this;
    }

    /** Tags to find the email by, e.g. {@code type=welcome}. */
    public Builder tags(Map<String, String> tags) {
      Fields.put(body, "tags", tags == null ? null : new LinkedHashMap<String, Object>(tags));
      return this;
    }

    /** Adds one tag. */
    public Builder tag(String name, String value) {
      Fields.putEntry(body, "tags", name, value);
      return this;
    }

    /** When to send: ISO 8601 with an offset, e.g. 2026-12-10T09:00:00+05:30. A future time, at most 30 days ahead, saves the email as scheduled. */
    public Builder scheduledAt(String scheduledAt) {
      Fields.put(body, "scheduled_at", scheduledAt);
      return this;
    }

    /** Like {@link #scheduledAt(String)}, from an {@link OffsetDateTime}. */
    public Builder scheduledAt(OffsetDateTime scheduledAt) {
      Fields.put(body, "scheduled_at", Fields.time(scheduledAt));
      return this;
    }

    /** Like {@link #scheduledAt(String)}, from an {@link Instant}, sent in UTC. */
    public Builder scheduledAt(Instant scheduledAt) {
      Fields.put(body, "scheduled_at", Fields.time(scheduledAt));
      return this;
    }

    /** Turns open tracking on or off. Left out, the default applies. */
    public Builder trackOpens(boolean trackOpens) {
      Fields.putEntry(body, "tracking", "opens", trackOpens);
      return this;
    }

    /** Turns click tracking on or off. Left out, the default applies. */
    public Builder trackClicks(boolean trackClicks) {
      Fields.putEntry(body, "tracking", "clicks", trackClicks);
      return this;
    }

    /** The options. */
    public SendEmailOptions build() {
      return new SendEmailOptions(body);
    }
  }
}
