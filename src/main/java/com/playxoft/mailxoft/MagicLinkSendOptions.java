package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** A sign-in link to send. */
public final class MagicLinkSendOptions {
  final Map<String, Object> body;

  private MagicLinkSendOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link MagicLinkSendOptions}. */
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

    /** The link in the email is this URL with {@code token=<token>} added to its query. */
    public Builder redirectUrl(String redirectUrl) {
      Fields.put(body, "redirect_url", redirectUrl);
      return this;
    }

    /** Seconds the link stays valid, 60 to 86400. Default 900. */
    public Builder expiresIn(int expiresIn) {
      Fields.put(body, "expires_in", expiresIn);
      return this;
    }

    public Builder from(String from) {
      Fields.put(body, "from", from);
      return this;
    }

    /** Shown in the email. Default: the display name of the sender, then the workspace name. */
    public Builder appName(String appName) {
      Fields.put(body, "app_name", appName);
      return this;
    }

    /** The options. */
    public MagicLinkSendOptions build() {
      return new MagicLinkSendOptions(body);
    }
  }
}
