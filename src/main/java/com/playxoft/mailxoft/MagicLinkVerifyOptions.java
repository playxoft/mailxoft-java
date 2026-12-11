package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** A sign-in token to check. */
public final class MagicLinkVerifyOptions {
  final Map<String, Object> body;

  private MagicLinkVerifyOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link MagicLinkVerifyOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder token(String token) {
      Fields.put(body, "token", token);
      return this;
    }

    /** When given, a link sent for another purpose is invalid. */
    public Builder purpose(String purpose) {
      Fields.put(body, "purpose", purpose);
      return this;
    }

    /** The options. */
    public MagicLinkVerifyOptions build() {
      return new MagicLinkVerifyOptions(body);
    }
  }
}
