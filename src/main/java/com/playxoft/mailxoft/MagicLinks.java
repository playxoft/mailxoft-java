package com.playxoft.mailxoft;

/**
 * Sign-in links ({@code /v1/magic-links}). A send always carries an idempotency key, so a retry
 * never emails a second link. A verify is never retried: a retry could use up a link that already
 * worked.
 */
public final class MagicLinks {
  private final Transport http;

  MagicLinks(Transport http) {
    this.http = http;
  }

  /**
   * Emails a link to {@code redirect_url?token=<token>}. {@code POST /v1/magic-links/send}. With a
   * test key ({@code mx_test_...}) the answer has the token in {@link MagicLinkSendResponse#getTestToken()}.
   */
  public MagicLinkSendResponse send(MagicLinkSendOptions options) {
    return send(options, null);
  }

  /** Like {@link #send(MagicLinkSendOptions)}, with your own idempotency key. */
  public MagicLinkSendResponse send(MagicLinkSendOptions options, RequestOptions requestOptions) {
    return http.send(Transport.post("/magic-links/send", MagicLinkSendResponse::new)
        .body(options.body)
        .idempotencyKey(RequestOptions.keyOf(requestOptions)));
  }

  /** Checks a token. {@code POST /v1/magic-links/verify}. A token works once; on success the answer has the email. */
  public MagicLinkVerifyResponse verify(MagicLinkVerifyOptions options) {
    return http.send(Transport.post("/magic-links/verify", MagicLinkVerifyResponse::new).body(options.body));
  }
}
