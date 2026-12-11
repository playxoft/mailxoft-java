package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A webhook endpoint to add. */
public final class CreateWebhookOptions {
  final Map<String, Object> body;

  private CreateWebhookOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateWebhookOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** An https URL. */
    public Builder url(String url) {
      Fields.put(body, "url", url);
      return this;
    }

    /** The event types it gets, e.g. {@link WebhookEvent#EMAIL_BOUNCED}. */
    public Builder events(String... events) {
      Fields.put(body, "events", Fields.list(events));
      return this;
    }

    /** The event types it gets, e.g. {@link WebhookEvent#EMAIL_BOUNCED}. */
    public Builder events(List<String> events) {
      Fields.put(body, "events", Fields.list(events));
      return this;
    }

    public Builder description(String description) {
      Fields.put(body, "description", description);
      return this;
    }

    /** The options. */
    public CreateWebhookOptions build() {
      return new CreateWebhookOptions(body);
    }
  }
}
