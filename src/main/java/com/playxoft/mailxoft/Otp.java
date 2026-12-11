package com.playxoft.mailxoft;

/**
 * One-time codes ({@code /v1/otp}). A send always carries an idempotency key, so a retry never
 * emails a second code. A verify is never retried: a retry could use up a code that already worked.
 */
public final class Otp {
  private final Transport http;

  Otp(Transport http) {
    this.http = http;
  }

  /**
   * Emails a one-time code. {@code POST /v1/otp/send}. With a test key ({@code mx_test_...}) the
   * answer has the code in {@link OtpSendResponse#getTestCode()}.
   */
  public OtpSendResponse send(OtpSendOptions options) {
    return send(options, null);
  }

  /** Like {@link #send(OtpSendOptions)}, with your own idempotency key. */
  public OtpSendResponse send(OtpSendOptions options, RequestOptions requestOptions) {
    return http.send(Transport.post("/otp/send", OtpSendResponse::new)
        .body(options.body)
        .idempotencyKey(RequestOptions.keyOf(requestOptions)));
  }

  /** Checks a code. {@code POST /v1/otp/verify}. A code works once. */
  public OtpVerifyResponse verify(OtpVerifyOptions options) {
    return http.send(Transport.post("/otp/verify", OtpVerifyResponse::new).body(options.body));
  }

  /** Shortcut for {@code verify(options).isValid()}. */
  public boolean isValid(OtpVerifyOptions options) {
    return verify(options).isValid();
  }
}
