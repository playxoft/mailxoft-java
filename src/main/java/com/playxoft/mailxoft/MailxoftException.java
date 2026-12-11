package com.playxoft.mailxoft;

import java.time.Duration;

/**
 * Thrown for every failed API call, after retries.
 *
 * <pre>{@code
 * try {
 *   mailxoft.emails().send(email);
 * } catch (MailxoftException e) {
 *   if (ErrorCode.DOMAIN_NOT_VERIFIED.equals(e.getCode())) { ... }
 * }
 * }</pre>
 */
public class MailxoftException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private final int status;
  private final String code;
  private final String docs;
  private final transient Object details;
  private final String requestId;
  private final Duration retryAfter;

  MailxoftException(int status, String code, String message, String docs, Object details,
      String requestId, Duration retryAfter, Throwable cause) {
    super(message, cause);
    this.status = status;
    this.code = code;
    this.docs = docs == null ? "" : docs;
    this.details = details;
    this.requestId = requestId;
    this.retryAfter = retryAfter;
  }

  /** The HTTP status, or 0 when no answer arrived (network error or timeout). */
  public int getStatus() {
    return status;
  }

  /** A stable code, e.g. {@code domain_not_verified}. See {@link ErrorCode}. */
  public String getCode() {
    return code;
  }

  /** A link to the docs for this code. Empty for the SDK's own codes. */
  public String getDocs() {
    return docs;
  }

  /**
   * Extra information when the API sends it, e.g. each validation problem, as parsed JSON (maps,
   * lists, strings, numbers and booleans). Null when there is none.
   */
  public Object getDetails() {
    return details;
  }

  /** The x-request-id (or Cloudflare cf-ray) header. Include it when you report a problem. */
  public String getRequestId() {
    return requestId;
  }

  /** The wait the Retry-After header asked for, or null when there was none. */
  public Duration getRetryAfter() {
    return retryAfter;
  }

  @Override
  public String toString() {
    return "MailxoftException{status=" + status + ", code=" + code + ", message=" + getMessage()
        + (requestId == null ? "" : ", requestId=" + requestId) + "}";
  }
}
