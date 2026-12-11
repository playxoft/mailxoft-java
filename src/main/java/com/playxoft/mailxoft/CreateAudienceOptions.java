package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** An audience to add. */
public final class CreateAudienceOptions {
  final Map<String, Object> body;

  private CreateAudienceOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateAudienceOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    public Builder description(String description) {
      Fields.put(body, "description", description);
      return this;
    }

    /** The options. */
    public CreateAudienceOptions build() {
      return new CreateAudienceOptions(body);
    }
  }
}
