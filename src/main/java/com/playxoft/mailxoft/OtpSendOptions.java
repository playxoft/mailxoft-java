package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** A one-time code to send. */
public final class OtpSendOptions {
  final Map<String, Object> body;

  private OtpSendOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link OtpSendOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** A bare address, e.g. you@example.com. */
    public Builder email(String email) {
      Fields.put(body, "email", email);
      return this;
    }

    /** What the code is for, e.g. {@code login}. Lowercase letters, numbers, - and _. */
    public Builder purpose(String purpose) {
      Fields.put(body, "purpose", purpose);
      return this;
    }

    /** Digits in the code, 4 to 10. Default 6. */
    public Builder length(int length) {
      Fields.put(body, "length", length);
      return this;
    }

    /** Seconds the code stays valid, 60 to 3600. Default 600. */
    public Builder expiresIn(int expiresIn) {
      Fields.put(body, "expires_in", expiresIn);
      return this;
    }

    public Builder from(String from) {
      Fields.put(body, "from", from);
      return this;
    }

    /** The slug of a template to send instead of the built-in email. It gets the variables code, app_name and expires_in_minutes. */
    public Builder template(String template) {
      Fields.put(body, "template", template);
      return this;
    }

    /** Shown in the email. Default: the display name of the sender, then the workspace name. */
    public Builder appName(String appName) {
      Fields.put(body, "app_name", appName);
      return this;
    }

    /** The options. */
    public OtpSendOptions build() {
      return new OtpSendOptions(body);
    }
  }
}
