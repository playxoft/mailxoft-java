package com.playxoft.mailxoft;

/** How a test event went. */
public final class WebhookTestResult {
  private final String deliveryId;
  private final boolean succeeded;
  private final Integer responseStatus;
  private final String error;
  private final Integer durationMs;

  WebhookTestResult(JsonObject json) {
    this.deliveryId = json.string("delivery_id");
    this.succeeded = json.bool("succeeded");
    this.responseStatus = json.integerOrNull("response_status");
    this.error = json.string("error");
    this.durationMs = json.integerOrNull("duration_ms");
  }

  public String getDeliveryId() {
    return deliveryId;
  }

  public boolean isSucceeded() {
    return succeeded;
  }

  public Integer getResponseStatus() {
    return responseStatus;
  }

  public String getError() {
    return error;
  }

  public Integer getDurationMs() {
    return durationMs;
  }
}
