package com.playxoft.mailxoft;

/**
 * Extra options for one call: today, the idempotency key of a send.
 *
 * <pre>{@code
 * mailxoft.emails().send(email, RequestOptions.idempotencyKey("receipt-" + order.getId()));
 * }</pre>
 */
public final class RequestOptions {
  private final String idempotencyKey;

  private RequestOptions(String idempotencyKey) {
    this.idempotencyKey = idempotencyKey;
  }

  /**
   * Sends the {@code Idempotency-Key} header (1 to 256 characters). The same key within 24 hours
   * returns the first answer and never sends twice. Without it the SDK makes a random key per call,
   * so its own retries are safe; pass your own to also cover your code running twice.
   */
  public static RequestOptions idempotencyKey(String key) {
    if (key == null || key.isEmpty()) {
      throw new IllegalArgumentException("Mailxoft: the idempotency key must not be empty.");
    }
    return new RequestOptions(key);
  }

  public String getIdempotencyKey() {
    return idempotencyKey;
  }

  /** The key to send: the given one, else a new random one. */
  static String keyOf(RequestOptions options) {
    return options == null || options.idempotencyKey == null ? Transport.newIdempotencyKey() : options.idempotencyKey;
  }
}
