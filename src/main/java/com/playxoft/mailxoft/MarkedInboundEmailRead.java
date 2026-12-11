package com.playxoft.mailxoft;

import java.time.Instant;

/** The answer of marking a received email read. */
public final class MarkedInboundEmailRead {
  private final String id;
  private final Instant readAt;

  MarkedInboundEmailRead(JsonObject json) {
    this.id = json.string("id");
    this.readAt = json.instant("read_at");
  }

  public String getId() {
    return id;
  }

  public Instant getReadAt() {
    return readAt;
  }
}
