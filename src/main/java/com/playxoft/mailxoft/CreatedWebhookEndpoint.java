package com.playxoft.mailxoft;

/** A new endpoint with its signing secret, shown only in this answer. */
public final class CreatedWebhookEndpoint extends WebhookEndpoint {
  private final String secret;

  CreatedWebhookEndpoint(JsonObject json) {
    super(json);
    this.secret = json.string("secret");
  }

  /** The signing secret ({@code whsec_...}). Store it: it is shown only once. */
  public String getSecret() {
    return secret;
  }
}
