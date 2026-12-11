package com.playxoft.mailxoft;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Checks that a webhook request came from Mailxoft. It needs no API key.
 *
 * <p>Mailxoft signs every webhook with {@code Mailxoft-Signature: t=<unix seconds>,v1=<hex>}, the
 * HMAC-SHA256 of {@code "<t>.<raw body>"} keyed with the endpoint's signing secret ({@code whsec_...}).
 *
 * <pre>{@code
 * byte[] rawBody = request.getInputStream().readAllBytes();
 * WebhookEvent event = WebhookVerifier.verify(rawBody, request.getHeader("Mailxoft-Signature"), secret);
 * }</pre>
 *
 * <p>Prefer the {@code byte[]} overloads: read the body as bytes, exactly as received. A text
 * reader may decode it with another charset (a servlet's {@code getReader()} uses ISO-8859-1
 * unless told otherwise), which breaks the signature on non-ASCII text.
 */
public final class WebhookVerifier {
  /** The header that carries the signature. */
  public static final String SIGNATURE_HEADER = "Mailxoft-Signature";

  /** How far a signature timestamp may be from now: 5 minutes. */
  public static final Duration DEFAULT_TOLERANCE = Duration.ofMinutes(5);

  private WebhookVerifier() {}

  /**
   * Checks the signature header against the raw body and returns the parsed event. Pass the body
   * exactly as received, before any JSON parsing. The text is turned back into UTF-8 bytes, so it
   * must have been decoded as UTF-8; when in doubt use {@link #verify(byte[], String, String)}.
   *
   * @throws MailxoftWebhookException when the request did not come from Mailxoft or is more than 5
   *     minutes old
   * @throws IllegalArgumentException when the secret is empty
   */
  public static WebhookEvent verify(String payload, String signatureHeader, String secret) {
    return verify(bytes(payload), signatureHeader, secret, DEFAULT_TOLERANCE);
  }

  /** Like {@link #verify(String, String, String)}, with the body as bytes. */
  public static WebhookEvent verify(byte[] payload, String signatureHeader, String secret) {
    return verify(payload, signatureHeader, secret, DEFAULT_TOLERANCE);
  }

  /**
   * Like {@link #verify(String, String, String)}, reading the signature from a map of headers such
   * as {@code HttpHeaders} or a servlet's headers. Names are matched in any case; values may be
   * strings or lists of strings.
   */
  public static WebhookEvent verify(String payload, Map<String, ?> headers, String secret) {
    return verify(bytes(payload), header(headers), secret, DEFAULT_TOLERANCE);
  }

  /** Like {@link #verify(String, Map, String)}, with the body as bytes. */
  public static WebhookEvent verify(byte[] payload, Map<String, ?> headers, String secret) {
    return verify(payload, header(headers), secret, DEFAULT_TOLERANCE);
  }

  /** Like {@link #verify(byte[], String, String)}, with another limit on the signature's age. */
  public static WebhookEvent verify(byte[] payload, String signatureHeader, String secret, Duration tolerance) {
    return verify(payload, signatureHeader, secret, tolerance, Clock.systemUTC());
  }

  static WebhookEvent verify(byte[] payload, String header, String secret, Duration tolerance, Clock clock) {
    if (secret == null || secret.isEmpty()) {
      throw new IllegalArgumentException("Mailxoft: the webhook signing secret is required.");
    }
    if (payload == null) {
      payload = new byte[0];
    }
    if (header == null || header.trim().isEmpty()) {
      throw new MailxoftWebhookException(MailxoftWebhookException.MISSING_SIGNATURE,
          "The Mailxoft-Signature header is missing.");
    }

    long timestamp = -1;
    List<byte[]> signatures = new ArrayList<>();
    for (String part : header.split(",")) {
      String[] pair = part.trim().split("=", 2);
      String value = pair.length == 2 ? pair[1] : "";
      if ("t".equals(pair[0]) && value.matches("\\d{1,18}")) {
        timestamp = Long.parseLong(value);
      } else if ("v1".equals(pair[0])) {
        byte[] signature = fromHex(value);
        if (signature != null) {
          signatures.add(signature);
        }
      }
    }
    if (timestamp < 0 || signatures.isEmpty()) {
      throw new MailxoftWebhookException(MailxoftWebhookException.INVALID_SIGNATURE,
          "The Mailxoft-Signature header is malformed.");
    }

    long toleranceSeconds = tolerance.getSeconds();
    if (Math.abs(clock.instant().getEpochSecond() - timestamp) > toleranceSeconds) {
      throw new MailxoftWebhookException(MailxoftWebhookException.TIMESTAMP_OUT_OF_RANGE,
          "The signature timestamp is more than " + toleranceSeconds + " seconds away from now.");
    }

    byte[] expected = hmac(secret, timestamp, payload);
    boolean valid = false;
    // MessageDigest.isEqual compares in constant time. Several v1 values are allowed: any match is enough.
    for (byte[] signature : signatures) {
      if (MessageDigest.isEqual(signature, expected)) {
        valid = true;
        break;
      }
    }
    if (!valid) {
      throw new MailxoftWebhookException(MailxoftWebhookException.INVALID_SIGNATURE,
          "The signature does not match the body.");
    }

    WebhookEvent event;
    try {
      event = new WebhookEvent(JsonObject.of(Json.parse(new String(payload, StandardCharsets.UTF_8))));
    } catch (Json.ParseException e) {
      throw new MailxoftWebhookException(MailxoftWebhookException.INVALID_PAYLOAD,
          "The body is not a Mailxoft webhook event.");
    }
    if (event.getId() == null || event.getType() == null || event.getCreatedAt() == null || event.getData() == null) {
      throw new MailxoftWebhookException(MailxoftWebhookException.INVALID_PAYLOAD,
          "The body is not a Mailxoft webhook event.");
    }
    return event;
  }

  /** The hex HMAC-SHA256 signature of a payload, as Mailxoft computes it. Handy in tests. */
  static String sign(String secret, long timestamp, byte[] payload) {
    StringBuilder hex = new StringBuilder();
    for (byte b : hmac(secret, timestamp, payload)) {
      hex.append(String.format("%02x", b));
    }
    return hex.toString();
  }

  private static byte[] hmac(String secret, long timestamp, byte[] payload) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      mac.update((timestamp + ".").getBytes(StandardCharsets.UTF_8));
      return mac.doFinal(payload);
    } catch (NoSuchAlgorithmException | InvalidKeyException e) {
      // Every Java runtime has HmacSHA256, and any non-empty key works with it.
      throw new IllegalStateException("Mailxoft: HmacSHA256 is not available.", e);
    }
  }

  private static byte[] fromHex(String hex) {
    if (hex.length() != 64) {
      return null;
    }
    byte[] out = new byte[32];
    for (int i = 0; i < out.length; i++) {
      int high = Character.digit(hex.charAt(i * 2), 16);
      int low = Character.digit(hex.charAt(i * 2 + 1), 16);
      if (high < 0 || low < 0) {
        return null;
      }
      out[i] = (byte) ((high << 4) | low);
    }
    return out;
  }

  private static byte[] bytes(String payload) {
    return payload == null ? new byte[0] : payload.getBytes(StandardCharsets.UTF_8);
  }

  private static String header(Map<String, ?> headers) {
    if (headers == null) {
      return null;
    }
    for (Map.Entry<String, ?> entry : headers.entrySet()) {
      if (entry.getKey() == null || !entry.getKey().equalsIgnoreCase(SIGNATURE_HEADER) || entry.getValue() == null) {
        continue;
      }
      Object value = entry.getValue();
      if (value instanceof Collection) {
        List<String> parts = new ArrayList<>();
        for (Object item : (Collection<?>) value) {
          parts.add(String.valueOf(item));
        }
        return String.join(",", parts);
      }
      return value.toString();
    }
    return null;
  }
}
