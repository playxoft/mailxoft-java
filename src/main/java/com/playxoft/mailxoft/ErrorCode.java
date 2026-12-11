package com.playxoft.mailxoft;

/**
 * The codes of {@link MailxoftException#getCode()}. The API may add codes; unknown ones are passed
 * through as they are. Each code is described at https://mail.playxoft.com/docs.
 */
public final class ErrorCode {
  private ErrorCode() {}

  public static final String BAD_REQUEST = "bad_request";
  public static final String UNAUTHORIZED = "unauthorized";
  public static final String INVALID_API_KEY = "invalid_api_key";
  public static final String API_KEY_REVOKED = "api_key_revoked";
  public static final String FORBIDDEN = "forbidden";
  public static final String RESTRICTED_API_KEY = "restricted_api_key";
  public static final String DOMAIN_NOT_VERIFIED = "domain_not_verified";
  public static final String DOMAIN_NOT_ALLOWED = "domain_not_allowed";
  public static final String WORKSPACE_PAUSED = "workspace_paused";
  public static final String PLAN_FEATURE_UNAVAILABLE = "plan_feature_unavailable";
  public static final String PLAN_LIMIT_REACHED = "plan_limit_reached";
  public static final String STORAGE_LIMIT_REACHED = "storage_limit_reached";
  public static final String NOT_FOUND = "not_found";
  public static final String TEMPLATE_NOT_FOUND = "template_not_found";
  public static final String CONFLICT = "conflict";
  public static final String IDEMPOTENCY_CONFLICT = "idempotency_conflict";
  public static final String EMAIL_NOT_CANCELABLE = "email_not_cancelable";
  public static final String EMAIL_NOT_RESCHEDULABLE = "email_not_reschedulable";
  public static final String BROADCAST_NOT_SENDABLE = "broadcast_not_sendable";
  public static final String BROADCAST_NOT_CANCELABLE = "broadcast_not_cancelable";
  public static final String PAYLOAD_TOO_LARGE = "payload_too_large";
  public static final String VALIDATION_ERROR = "validation_error";
  public static final String TEMPLATE_RENDER_ERROR = "template_render_error";
  public static final String RECIPIENT_SUPPRESSED = "recipient_suppressed";
  public static final String RATE_LIMITED = "rate_limited";
  public static final String QUOTA_EXCEEDED_DAILY = "quota_exceeded_daily";
  public static final String QUOTA_EXCEEDED_MONTHLY = "quota_exceeded_monthly";
  public static final String INTERNAL_ERROR = "internal_error";
  public static final String SES_ERROR = "ses_error";
  public static final String CLOUDFLARE_ERROR = "cloudflare_error";

  /** Set by the SDK: the request did not reach the API. The status is 0. */
  public static final String NETWORK_ERROR = "network_error";
  /** Set by the SDK: no answer within the timeout. The status is 0. */
  public static final String TIMEOUT = "timeout";
  /** Set by the SDK: the answer was not the API's JSON, e.g. an HTML error page from a proxy. */
  public static final String UNEXPECTED_RESPONSE = "unexpected_response";
}
