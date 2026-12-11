package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** The answer of a magic link send. */
public final class MagicLinkSendResponse {
  private final String id;
  private final Instant expiresAt;
  private final String testToken;
  private final List<String> warnings;

  MagicLinkSendResponse(JsonObject json) {
    this.id = json.string("id");
    this.expiresAt = json.instant("expires_at");
    this.testToken = json.string("test_token");
    this.warnings = json.strings("warnings");
  }

  public String getId() {
    return id;
  }

  public Instant getExpiresAt() {
    return expiresAt;
  }

  /** Only with a test key ({@code mx_test_...}): the token, so tests can verify it. Null with a live key. */
  public String getTestToken() {
    return testToken;
  }

  /** Only with a test key: what a live key would refuse the email for. Empty otherwise. */
  public List<String> getWarnings() {
    return warnings;
  }
}
