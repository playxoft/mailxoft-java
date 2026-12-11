package com.playxoft.mailxoft;

/**
 * Thrown by {@link WebhookVerifier} when a request did not come from Mailxoft, or is too old.
 * Answer 400 for it.
 */
public class MailxoftWebhookException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  /** No Mailxoft-Signature header. */
  public static final String MISSING_SIGNATURE = "missing_signature";
  /** The header is malformed, or the signature does not match the body and secret. */
  public static final String INVALID_SIGNATURE = "invalid_signature";
  /** The signature is older (or newer) than the tolerance. Stops replayed requests. */
  public static final String TIMESTAMP_OUT_OF_RANGE = "timestamp_out_of_range";
  /** The signed body is not a Mailxoft event. */
  public static final String INVALID_PAYLOAD = "invalid_payload";

  private final String code;

  MailxoftWebhookException(String code, String message) {
    super(message);
    this.code = code;
  }

  /** One of the constants of this class. */
  public String getCode() {
    return code;
  }
}
