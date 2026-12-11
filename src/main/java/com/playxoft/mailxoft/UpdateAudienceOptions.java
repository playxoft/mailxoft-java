package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** Changes to an audience. */
public final class UpdateAudienceOptions {
  final Map<String, Object> body;

  private UpdateAudienceOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateAudienceOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    /** Null clears it. */
    public Builder description(String description) {
      Fields.putNullable(body, "description", description);
      return this;
    }

    /** The options. */
    public UpdateAudienceOptions build() {
      return new UpdateAudienceOptions(body);
    }
  }
}
