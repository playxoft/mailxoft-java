package com.playxoft.mailxoft;

/** The answer of a cancel. */
public final class CancelEmailResponse {
  private final String id;
  private final String status;

  CancelEmailResponse(JsonObject json) {
    this.id = json.string("id");
    this.status = json.string("status");
  }

  public String getId() {
    return id;
  }

  public String getStatus() {
    return status;
  }
}
