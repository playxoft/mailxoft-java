package com.playxoft.mailxoft;

import java.time.Instant;

/** One open of an email. IP addresses are never stored. */
public final class EmailOpen {
  private final String id;
  private final Instant at;
  private final String userAgent;
  private final boolean machine;

  EmailOpen(JsonObject json) {
    this.id = json.string("id");
    this.at = json.instant("at");
    this.userAgent = json.string("user_agent");
    this.machine = json.bool("machine");
  }

  /** The event ID, also the webhook event ID. */
  public String getId() {
    return id;
  }

  public Instant getAt() {
    return at;
  }

  public String getUserAgent() {
    return userAgent;
  }

  /** True when it looks automatic. */
  public boolean isMachine() {
    return machine;
  }
}
