package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** The answer of an OTP send. */
public final class OtpSendResponse {
  private final String id;
  private final Instant expiresAt;
  private final String testCode;
  private final List<String> warnings;

  OtpSendResponse(JsonObject json) {
    this.id = json.string("id");
    this.expiresAt = json.instant("expires_at");
    this.testCode = json.string("test_code");
    this.warnings = json.strings("warnings");
  }

  public String getId() {
    return id;
  }

  public Instant getExpiresAt() {
    return expiresAt;
  }

  /** Only with a test key ({@code mx_test_...}): the code, so tests can verify it. Null with a live key. */
  public String getTestCode() {
    return testCode;
  }

  /** Only with a test key: what a live key would refuse the email for. Empty otherwise. */
  public List<String> getWarnings() {
    return warnings;
  }
}
