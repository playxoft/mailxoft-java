package com.playxoft.mailxoft;

/** The answer of a delivery retry: the new delivery. */
public final class RetriedWebhookDelivery {
  private final String deliveryId;

  RetriedWebhookDelivery(JsonObject json) {
    this.deliveryId = json.string("delivery_id");
  }

  public String getDeliveryId() {
    return deliveryId;
  }
}
