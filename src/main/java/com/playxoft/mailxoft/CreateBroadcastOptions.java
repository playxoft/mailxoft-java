package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A broadcast draft. Only the name is needed. */
public final class CreateBroadcastOptions {
  final Map<String, Object> body;

  private CreateBroadcastOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateBroadcastOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    /** On a verified domain, e.g. {@code Acme <news@news.example.com>}. */
    public Builder from(String from) {
      Fields.put(body, "from", from);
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

    public Builder subject(String subject) {
      Fields.put(body, "subject", subject);
      return this;
    }

    public Builder audienceId(String audienceId) {
      Fields.put(body, "audience_id", audienceId);
      return this;
    }

    /** A saved template to send instead of HTML and text. */
    public Builder templateId(String templateId) {
      Fields.put(body, "template_id", templateId);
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
    public CreateBroadcastOptions build() {
      return new CreateBroadcastOptions(body);
    }
  }
}
