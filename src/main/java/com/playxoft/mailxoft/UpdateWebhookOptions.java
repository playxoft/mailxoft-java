package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Changes to a webhook endpoint. */
public final class UpdateWebhookOptions {
  final Map<String, Object> body;

  private UpdateWebhookOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateWebhookOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder url(String url) {
      Fields.put(body, "url", url);
      return this;
    }

    public Builder events(String... events) {
      Fields.put(body, "events", Fields.list(events));
      return this;
    }

    public Builder events(List<String> events) {
      Fields.put(body, "events", Fields.list(events));
      return this;
    }

    public Builder enabled(boolean enabled) {
      Fields.put(body, "enabled", enabled);
      return this;
    }

    /** Null clears it. */
    public Builder description(String description) {
      Fields.putNullable(body, "description", description);
      return this;
    }

    /** The options. */
    public UpdateWebhookOptions build() {
      return new UpdateWebhookOptions(body);
    }
  }
}
