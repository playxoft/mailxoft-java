package com.playxoft.mailxoft;

/** A delivery with its payload and the start of the endpoint's answer. */
public final class WebhookDeliveryDetail extends WebhookDelivery {
  private final Object payload;
  private final String responseBody;

  WebhookDeliveryDetail(JsonObject json) {
    super(json);
    this.payload = json.raw("payload");
    this.responseBody = json.string("response_body");
  }

  /** The payload as parsed JSON (maps, lists, strings, numbers and booleans). */
  public Object getPayload() {
    return payload;
  }

  public String getResponseBody() {
    return responseBody;
  }
}
