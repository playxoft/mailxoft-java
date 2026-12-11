package com.playxoft.mailxoft;

/** A new signing secret. The old one stopped working. */
public final class RotatedWebhookSecret {
  private final String id;
  private final String secret;

  RotatedWebhookSecret(JsonObject json) {
    this.id = json.string("id");
    this.secret = json.string("secret");
  }

  public String getId() {
    return id;
  }

  public String getSecret() {
    return secret;
  }
}
