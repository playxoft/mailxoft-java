package com.playxoft.mailxoft;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** A new send time for a scheduled email. */
public final class UpdateEmailOptions {
  final Map<String, Object> body;

  private UpdateEmailOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateEmailOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** The new send time, ISO 8601 with an offset, in the future and at most 30 days ahead. */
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

    /** The options. */
    public UpdateEmailOptions build() {
      return new UpdateEmailOptions(body);
    }
  }
}
