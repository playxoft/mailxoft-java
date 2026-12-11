package com.playxoft.mailxoft;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/** Sends API calls and retries them when that is safe. */
final class Transport {
  static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
  static final int DEFAULT_MAX_RETRIES = 2;

  /** A Retry-After longer than this (e.g. a daily quota) is not waited for. */
  private static final long MAX_RETRY_AFTER_SECONDS = 60;

  private static final long BASE_DELAY_MS = 500;
  private static final long MAX_DELAY_MS = 8_000;

  /**
   * How many times a keyed request is tried again while the server says the same key is still
   * running (about a minute of waiting in all). See {@link #send}.
   */
  private static final int MAX_STILL_RUNNING_RETRIES = 10;

  /** Waits between tries. Swapped in tests. */
  interface Sleeper {
    void sleep(long millis) throws InterruptedException;
  }

  final String apiKey;
  final String baseUrl;
  final HttpClient http;
  final Duration timeout;
  final int maxRetries;

  // Swapped in tests so retries run without real waits or randomness.
  Sleeper sleeper = Thread::sleep;
  DoubleSupplier random = Math::random;
  Clock clock = Clock.systemUTC();

  Transport(String apiKey, String baseUrl, HttpClient http, Duration timeout, int maxRetries) {
    this.apiKey = apiKey;
    this.baseUrl = baseUrl;
    this.http = http;
    this.timeout = timeout;
    this.maxRetries = maxRetries;
  }

  /** One API call. Build it with {@link #get}, {@link #post}, {@link #patch} or {@link #delete}. */
  static final class Call<T> {
    final String method;
    final String path;
    final Function<JsonObject, T> mapper;
    Map<String, String> query = Collections.emptyMap();
    Object body;
    String idempotencyKey;
    /** A POST that changes nothing on the server, so it is safe to retry without a key. */
    boolean safeToRetry;
    /**
     * Runs when the call is about to fail after an earlier try got no answer (timeout or network
     * error), so that try may have done the work. Returns the result to use, or null to fail.
     */
    Function<MailxoftException, T> afterLostAnswer;

    private Call(String method, String path, Function<JsonObject, T> mapper) {
      this.method = method;
      this.path = path;
      this.mapper = mapper;
    }

    Call<T> query(Map<String, String> query) {
      this.query = query;
      return this;
    }

    Call<T> body(Object body) {
      this.body = body;
      return this;
    }

    Call<T> idempotencyKey(String key) {
      this.idempotencyKey = key;
      return this;
    }

    Call<T> safeToRetry() {
      this.safeToRetry = true;
      return this;
    }

    Call<T> afterLostAnswer(Function<MailxoftException, T> recover) {
      this.afterLostAnswer = recover;
      return this;
    }
  }

  static <T> Call<T> get(String path, Function<JsonObject, T> mapper) {
    return new Call<>("GET", path, mapper);
  }

  static <T> Call<T> post(String path, Function<JsonObject, T> mapper) {
    return new Call<>("POST", path, mapper);
  }

  static <T> Call<T> patch(String path, Function<JsonObject, T> mapper) {
    return new Call<>("PATCH", path, mapper);
  }

  static <T> Call<T> delete(String path, Function<JsonObject, T> mapper) {
    return new Call<>("DELETE", path, mapper);
  }

  /** A random key, so the SDK's own retries of a send never send twice. */
  static String newIdempotencyKey() {
    return UUID.randomUUID().toString();
  }

  /**
   * Sends one call and retries it when that is safe (see {@link #retryDelay}).
   *
   * <p>A keyed request whose answer was lost (timeout or network error) may still be running on the
   * server, which then answers a retry with 409 idempotency_conflict ("still running"). That retry
   * is tried again with backoff, up to MAX_STILL_RUNNING_RETRIES times on top of maxRetries, until
   * the server returns the stored answer of the first try. Then it throws that 409.
   */
  <T> T send(Call<T> call) {
    String url = baseUrl + "/v1" + call.path + queryString(call.query);
    String body = call.body == null ? null : Json.write(call.body);

    // A POST without an idempotency key might run twice, so it is only sent once.
    boolean retriesAllowed = !"POST".equals(call.method) || call.idempotencyKey != null || call.safeToRetry;
    int retries = 0;
    int stillRunningRetries = 0;
    // True once a try got no answer: the server may have done the work anyway.
    boolean lostAnswer = false;

    while (true) {
      try {
        return attempt(call, url, body);
      } catch (MailxoftException err) {
        if (Thread.currentThread().isInterrupted()) {
          throw err;
        }
        if (err.getStatus() == 0) {
          lostAnswer = true;
        }
        long delay = -1;
        if (lostAnswer && call.idempotencyKey != null && isStillRunning(err)) {
          if (stillRunningRetries < MAX_STILL_RUNNING_RETRIES) {
            delay = backoff(stillRunningRetries++);
          }
        } else if (retriesAllowed && retries < maxRetries) {
          delay = retryDelay(err, retries++);
        }
        if (delay >= 0) {
          pause(delay, err);
          continue;
        }
        if (lostAnswer && call.afterLostAnswer != null) {
          T recovered = call.afterLostAnswer.apply(err);
          if (recovered != null) {
            return recovered;
          }
        }
        throw err;
      }
    }
  }

  private void pause(long millis, MailxoftException err) {
    try {
      sleeper.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw err;
    }
  }

  private static String queryString(Map<String, String> query) {
    StringBuilder out = new StringBuilder();
    for (Map.Entry<String, String> entry : query.entrySet()) {
      if (entry.getValue() == null) {
        continue;
      }
      out.append(out.length() == 0 ? '?' : '&');
      out.append(Fields.encode(entry.getKey())).append('=').append(Fields.encode(entry.getValue()));
    }
    return out.toString();
  }

  /** One HTTP call. Returns the mapped answer or throws a MailxoftException. */
  private <T> T attempt(Call<T> call, String url, String body) {
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
        .timeout(timeout)
        .header("Authorization", "Bearer " + apiKey)
        .header("Accept", "application/json")
        .header("User-Agent", "mailxoft-java/" + Mailxoft.VERSION);
    if (body != null) {
      request.header("Content-Type", "application/json");
    }
    if (call.idempotencyKey != null) {
      request.header("Idempotency-Key", call.idempotencyKey);
    }
    request.method(call.method, body == null
        ? HttpRequest.BodyPublishers.noBody()
        : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));

    HttpResponse<byte[]> response;
    try {
      response = http.send(request.build(), HttpResponse.BodyHandlers.ofByteArray());
    } catch (HttpTimeoutException e) {
      throw new MailxoftException(0, ErrorCode.TIMEOUT,
          "No answer from Mailxoft within " + timeout.toMillis() + " ms.", "", null, null, null, e);
    } catch (IOException e) {
      String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
      throw new MailxoftException(0, ErrorCode.NETWORK_ERROR, "Could not reach Mailxoft: " + reason, "", null, null, null, e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new MailxoftException(0, ErrorCode.NETWORK_ERROR, "The request was interrupted.", "", null, null, null, e);
    }

    int status = response.statusCode();
    if (status >= 300 && status < 400) {
      // Redirects are never followed (see Mailxoft.Builder#httpClient): the base URL is wrong.
      throw unexpected(response);
    }
    String text = new String(response.body(), StandardCharsets.UTF_8);
    if (status >= 200 && status < 300) {
      try {
        JsonObject json = text.isBlank() ? JsonObject.EMPTY : JsonObject.of(Json.parse(text));
        return call.mapper.apply(json);
      } catch (Json.ParseException e) {
        throw unexpected(response);
      }
    }
    throw errorFromResponse(response, text);
  }

  private static String requestId(HttpHeaders headers) {
    return headers.firstValue("x-request-id").orElse(headers.firstValue("cf-ray").orElse(null));
  }

  /** Retry-After: a number of seconds or an HTTP date. */
  Duration parseRetryAfter(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      double seconds = Double.parseDouble(value.trim());
      if (seconds < 0 || Double.isNaN(seconds) || Double.isInfinite(seconds)) {
        return null;
      }
      return Duration.ofMillis(Math.round(seconds * 1000));
    } catch (NumberFormatException notSeconds) {
      // Try an HTTP date below.
    }
    try {
      ZonedDateTime date = ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME);
      long millis = Duration.between(clock.instant(), date.toInstant()).toMillis();
      return Duration.ofSeconds(Math.max(0, (millis + 999) / 1000));
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  private MailxoftException unexpected(HttpResponse<?> response) {
    return new MailxoftException(response.statusCode(), ErrorCode.UNEXPECTED_RESPONSE,
        "Unexpected answer from Mailxoft (HTTP " + response.statusCode() + ").", "", null,
        requestId(response.headers()), parseRetryAfter(response.headers().firstValue("retry-after").orElse(null)), null);
  }

  private MailxoftException errorFromResponse(HttpResponse<?> response, String text) {
    JsonObject error;
    try {
      error = JsonObject.of(Json.parse(text)).object("error", o -> o);
    } catch (Json.ParseException e) {
      return unexpected(response);
    }
    if (error == null || !(error.raw("code") instanceof String) || !(error.raw("message") instanceof String)) {
      return unexpected(response);
    }
    String docs = error.raw("docs") instanceof String ? (String) error.raw("docs") : "";
    // A newer server may send a code this SDK version does not list yet; it is passed through as is.
    return new MailxoftException(response.statusCode(), error.string("code"), error.string("message"), docs,
        error.raw("details"), requestId(response.headers()),
        parseRetryAfter(response.headers().firstValue("retry-after").orElse(null)), null);
  }

  /** The server's answer to a repeat of a keyed request that has not finished yet. */
  private static boolean isStillRunning(MailxoftException err) {
    Object details = err.getDetails();
    return ErrorCode.IDEMPOTENCY_CONFLICT.equals(err.getCode())
        && details instanceof Map
        && "in_progress".equals(((Map<?, ?>) details).get("reason"));
  }

  /**
   * Milliseconds to wait before the next try, or -1 when the error should not be retried. Retries
   * 429, 5xx, network errors and timeouts.
   */
  private long retryDelay(MailxoftException err, int attempt) {
    int status = err.getStatus();
    boolean retryable = status == 0 || status == 429 || status >= 500;
    if (!retryable) {
      return -1;
    }
    Duration retryAfter = err.getRetryAfter();
    if (retryAfter != null) {
      if (retryAfter.getSeconds() > MAX_RETRY_AFTER_SECONDS) {
        return -1;
      }
      // A little jitter so many clients told to wait the same time do not all come back at once.
      return retryAfter.toMillis() + (long) (random.getAsDouble() * 250);
    }
    return backoff(attempt);
  }

  /** Exponential backoff (0.5 s, 1 s, 2 s, ... up to 8 s), with jitter between half and the full wait. */
  private long backoff(int attempt) {
    long wait = Math.min(MAX_DELAY_MS, BASE_DELAY_MS << Math.min(attempt, 10));
    return wait / 2 + (long) (random.getAsDouble() * (wait / 2));
  }

  /** {@code /<resource>/<id><action>}, with the ID encoded. */
  static String itemPath(String resource, String id, String action) {
    return "/" + resource + "/" + Fields.encode(Fields.requireId(id, "The ID")) + action;
  }

  /** Copies a query and sets one value. */
  static Map<String, String> withValue(Map<String, String> query, String name, String value) {
    Map<String, String> copy = new LinkedHashMap<>(query);
    if (value == null) {
      copy.remove(name);
    } else {
      copy.put(name, value);
    }
    return copy;
  }
}
