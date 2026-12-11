package com.playxoft.mailxoft;

import java.util.List;

/** The answer of a batch: one answer per email, in the order of the request. */
public final class BatchSendResponse {
  private final List<SendEmailResponse> data;

  BatchSendResponse(JsonObject json) {
    this.data = json.list("data", SendEmailResponse::new);
  }

  public List<SendEmailResponse> getData() {
    return data;
  }
}
