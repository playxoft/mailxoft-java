package com.playxoft.mailxoft;

/** The answer of a broadcast cancel. */
public final class CancelBroadcastResponse {
  private final String id;
  private final String status;
  private final int canceledEmails;

  CancelBroadcastResponse(JsonObject json) {
    this.id = json.string("id");
    this.status = json.string("status");
    this.canceledEmails = json.integer("canceled_emails");
  }

  public String getId() {
    return id;
  }

  public String getStatus() {
    return status;
  }

  public int getCanceledEmails() {
    return canceledEmails;
  }
}
