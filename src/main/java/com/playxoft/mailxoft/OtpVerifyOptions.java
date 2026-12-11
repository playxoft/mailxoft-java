package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** A one-time code to check. */
public final class OtpVerifyOptions {
  final Map<String, Object> body;

  private OtpVerifyOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link OtpVerifyOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder email(String email) {
      Fields.put(body, "email", email);
      return this;
    }

    public Builder purpose(String purpose) {
      Fields.put(body, "purpose", purpose);
      return this;
    }

    public Builder code(String code) {
      Fields.put(body, "code", code);
      return this;
    }

    /** The options. */
    public OtpVerifyOptions build() {
      return new OtpVerifyOptions(body);
    }
  }
}
