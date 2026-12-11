package com.playxoft.mailxoft;

import java.time.Instant;

/** One link click of an email. */
public final class EmailClick {
  private final String id;
  private final Instant at;
  private final String userAgent;
  private final boolean machine;
  private final String url;

  EmailClick(JsonObject json) {
    this.id = json.string("id");
    this.at = json.instant("at");
    this.userAgent = json.string("user_agent");
    this.machine = json.bool("machine");
    this.url = json.string("url");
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

  /** The link that was clicked. */
  public String getUrl() {
    return url;
  }
}
