package com.playxoft.mailxoft;

/** The answer of a magic link check. */
public final class MagicLinkVerifyResponse {
  private final boolean valid;
  private final String email;
  private final String purpose;
  private final String reason;

  MagicLinkVerifyResponse(JsonObject json) {
    this.valid = json.bool("valid");
    this.email = json.string("email");
    this.purpose = json.string("purpose");
    this.reason = json.string("reason");
  }

  public boolean isValid() {
    return valid;
  }

  /** The address the link was sent to, when valid. */
  public String getEmail() {
    return email;
  }

  public String getPurpose() {
    return purpose;
  }

  /** Why a link did not work: {@code expired}, {@code invalid}, {@code already_used} or {@code not_found}. Null when valid. */
  public String getReason() {
    return reason;
  }
}
