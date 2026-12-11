package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** A domain to add. */
public final class CreateDomainOptions {
  final Map<String, Object> body;

  private CreateDomainOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateDomainOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** e.g. example.com. */
    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    /** {@code sending} (the default) or {@code broadcast}. */
    public Builder purpose(String purpose) {
      Fields.put(body, "purpose", purpose);
      return this;
    }

    /** The options. */
    public CreateDomainOptions build() {
      return new CreateDomainOptions(body);
    }
  }
}
