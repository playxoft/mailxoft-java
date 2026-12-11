package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Changes to a draft, scheduled or paused broadcast. Null clears a field. */
public final class UpdateBroadcastOptions {
  final Map<String, Object> body;

  private UpdateBroadcastOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateBroadcastOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    public Builder from(String from) {
      Fields.putNullable(body, "from", from);
      return this;
    }

    public Builder replyTo(String... replyTo) {
      Fields.put(body, "reply_to", Fields.list(replyTo));
      return this;
    }

    public Builder replyTo(List<String> replyTo) {
      Fields.putNullable(body, "reply_to", Fields.list(replyTo));
      return this;
    }

    public Builder subject(String subject) {
      Fields.put(body, "subject", subject);
      return this;
    }

    public Builder audienceId(String audienceId) {
      Fields.putNullable(body, "audience_id", audienceId);
      return this;
    }

    public Builder templateId(String templateId) {
      Fields.putNullable(body, "template_id", templateId);
      return this;
    }

    public Builder html(String html) {
      Fields.putNullable(body, "html", html);
      return this;
    }

    public Builder text(String text) {
      Fields.putNullable(body, "text", text);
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
    public UpdateBroadcastOptions build() {
      return new UpdateBroadcastOptions(body);
    }
  }
}
