package com.playxoft.mailxoft;

import java.util.List;

/** The answer of a send. */
public final class SendEmailResponse {
  private final String id;
  private final String status;
  private final List<String> suppressed;
  private final List<String> warnings;

  SendEmailResponse(JsonObject json) {
    this.id = json.string("id");
    this.status = json.string("status");
    this.suppressed = json.strings("suppressed");
    this.warnings = json.strings("warnings");
  }

  public String getId() {
    return id;
  }

  /** {@code queued}, or {@code scheduled} for a future send time. */
  public String getStatus() {
    return status;
  }

  /** Addresses dropped because they are on the suppression list. Empty when none. */
  public List<String> getSuppressed() {
    return suppressed;
  }

  /** Only with a test key: what a live key would refuse the email for, e.g. a from domain that is not verified yet. Empty otherwise. */
  public List<String> getWarnings() {
    return warnings;
  }
}
