package com.playxoft.mailxoft;

/** The answer of an OTP check. */
public final class OtpVerifyResponse {
  private final boolean valid;
  private final String reason;

  OtpVerifyResponse(JsonObject json) {
    this.valid = json.bool("valid");
    this.reason = json.string("reason");
  }

  public boolean isValid() {
    return valid;
  }

  /** Why a code did not work: {@code expired}, {@code invalid}, {@code too_many_attempts} or {@code not_found}. Null when valid. */
  public String getReason() {
    return reason;
  }
}
