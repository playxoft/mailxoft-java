package com.playxoft.mailxoft;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.function.Function;

/**
 * The Mailxoft client. Create one and reuse it: it is safe to share between threads.
 *
 * <pre>{@code
 * Mailxoft mailxoft = new Mailxoft(); // reads MAILXOFT_API_KEY
 *
 * SendEmailResponse sent = mailxoft.emails().send(SendEmailOptions.builder()
 *     .from("Acme <hello@example.com>")
 *     .to("you@example.com")
 *     .subject("Hello")
 *     .html("<p>It works.</p>")
 *     .build());
 * }</pre>
 *
 * <p>Failed calls throw a {@link MailxoftException} with a stable code. The client retries 429
 * answers, 5xx answers, network errors and timeouts when that is safe, and every send carries an
 * Idempotency-Key so a retry never sends twice. Docs: https://mail.playxoft.com/docs
 */
public final class Mailxoft {
  /** The SDK version. It is sent in the User-Agent header. */
  public static final String VERSION = "0.1.0";

  /**
   * The hosted Mailxoft. A self-hosted instance passes its own URL with {@link Builder#baseUrl}, or
   * sets the MAILXOFT_API_URL environment variable.
   */
  public static final String DEFAULT_BASE_URL = "https://mail.playxoft.com";

  /** The environment variable the API key is read from. */
  public static final String API_KEY_ENV = "MAILXOFT_API_KEY";

  /** The environment variable a self-hosted base URL is read from. */
  public static final String API_URL_ENV = "MAILXOFT_API_URL";

  final Transport transport;
  private final Emails emails;
  private final Analytics analytics;
  private final Otp otp;
  private final MagicLinks magicLinks;
  private final Webhooks webhooks;
  private final Domains domains;
  private final Templates templates;
  private final Audiences audiences;
  private final Contacts contacts;
  private final Broadcasts broadcasts;
  private final Suppressions suppressions;
  private final Inbound inbound;

  /**
   * A client with the API key from the MAILXOFT_API_KEY environment variable (and a self-hosted URL
   * from MAILXOFT_API_URL).
   *
   * @throws IllegalArgumentException when the key is missing or does not look like a Mailxoft key
   */
  public Mailxoft() {
    this(builder());
  }

  /**
   * A client with the given API key, {@code mx_live_...} or {@code mx_test_...}.
   *
   * @throws IllegalArgumentException when the key does not look like a Mailxoft key
   */
  public Mailxoft(String apiKey) {
    this(builder().apiKey(apiKey));
  }

  private Mailxoft(Builder builder) {
    String apiKey = Config.resolveApiKey(builder.apiKey, builder.env);
    String baseUrl = Config.resolveBaseUrl(builder.baseUrl, builder.env);
    Duration timeout = builder.timeout == null ? Transport.DEFAULT_TIMEOUT : builder.timeout;
    HttpClient http = builder.httpClient;
    if (http == null) {
      http = HttpClient.newBuilder()
          .connectTimeout(timeout)
          .followRedirects(HttpClient.Redirect.NEVER)
          // HTTP/2 needs TLS; plain http (a local instance) stays on HTTP/1.1.
          .version(baseUrl.startsWith("https:") ? HttpClient.Version.HTTP_2 : HttpClient.Version.HTTP_1_1)
          .build();
    }
    this.transport = new Transport(apiKey, baseUrl, http, timeout, builder.maxRetries);
    this.emails = new Emails(transport);
    this.analytics = new Analytics(transport);
    this.otp = new Otp(transport);
    this.magicLinks = new MagicLinks(transport);
    this.webhooks = new Webhooks(transport);
    this.domains = new Domains(transport);
    this.templates = new Templates(transport);
    this.audiences = new Audiences(transport);
    this.contacts = new Contacts(transport);
    this.broadcasts = new Broadcasts(transport);
    this.suppressions = new Suppressions(transport);
    this.inbound = new Inbound(transport);
  }

  /** A builder for a client with other settings. */
  public static Builder builder() {
    return new Builder();
  }

  /** Emails: send, batch, list, get, reschedule and cancel, with opens and clicks. */
  public Emails emails() {
    return emails;
  }

  /** Sending numbers for a range of days. */
  public Analytics analytics() {
    return analytics;
  }

  /** One-time codes, sent and checked for you. */
  public Otp otp() {
    return otp;
  }

  /** Sign-in links, sent and checked for you. */
  public MagicLinks magicLinks() {
    return magicLinks;
  }

  /** Webhook endpoints, and {@code verify} for the events they get. */
  public Webhooks webhooks() {
    return webhooks;
  }

  /** Sending domains. Needs a full access key. */
  public Domains domains() {
    return domains;
  }

  /** Templates. Needs a full access key. */
  public Templates templates() {
    return templates;
  }

  /** Audiences. Needs a full access key. */
  public Audiences audiences() {
    return audiences;
  }

  /** Contacts. Needs a full access key. */
  public Contacts contacts() {
    return contacts;
  }

  /** Broadcasts. Needs a full access key. */
  public Broadcasts broadcasts() {
    return broadcasts;
  }

  /** Addresses the workspace never sends to. Needs a full access key. */
  public Suppressions suppressions() {
    return suppressions;
  }

  /** Receiving email: addresses and the emails they got. Needs a full access key. */
  public Inbound inbound() {
    return inbound;
  }

  /**
   * Checks an address: syntax, MX records, disposable and role addresses, and the workspace
   * suppression list. {@code POST /v1/validate}.
   */
  public ValidateEmailResponse validate(String email) {
    // Validation changes nothing on the server, so it is safe to retry.
    return transport.send(Transport.post("/validate", ValidateEmailResponse::new)
        .body(Map.of("email", email))
        .safeToRetry());
  }

  /** Settings for a client. Everything is optional. */
  public static final class Builder {
    private String apiKey;
    private String baseUrl;
    private Duration timeout;
    private int maxRetries = Transport.DEFAULT_MAX_RETRIES;
    private HttpClient httpClient;
    private Function<String, String> env = System::getenv;

    private Builder() {}

    /** The API key. Default: the MAILXOFT_API_KEY environment variable. */
    public Builder apiKey(String apiKey) {
      this.apiKey = apiKey;
      return this;
    }

    /**
     * The Mailxoft host, e.g. {@code https://mail.example.com} for a self-hosted instance. A
     * trailing {@code /} or {@code /v1} is fine. Default: MAILXOFT_API_URL, else {@link #DEFAULT_BASE_URL}.
     */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /** The time limit of each attempt. Default: 30 seconds. */
    public Builder timeout(Duration timeout) {
      if (timeout == null || timeout.isNegative() || timeout.isZero()) {
        throw new IllegalArgumentException("Mailxoft: the timeout must be positive.");
      }
      this.timeout = timeout;
      return this;
    }

    /** Extra tries after a 429, a 5xx, a network error or a timeout. Default 2; 0 turns retries off. */
    public Builder maxRetries(int maxRetries) {
      if (maxRetries < 0) {
        throw new IllegalArgumentException("Mailxoft: maxRetries must be 0 or more.");
      }
      this.maxRetries = maxRetries;
      return this;
    }

    /**
     * The HTTP client to use, e.g. one with a proxy. Default: a new {@link HttpClient}.
     *
     * <p>It must not follow redirects ({@link HttpClient.Redirect#NEVER}, the default): a followed
     * redirect can turn a send into a GET, or send the request and the API key to another host. A
     * redirect answer fails with {@code unexpected_response}.
     *
     * @throws IllegalArgumentException when the client follows redirects
     */
    public Builder httpClient(HttpClient httpClient) {
      if (httpClient != null && httpClient.followRedirects() != HttpClient.Redirect.NEVER) {
        throw new IllegalArgumentException(
            "Mailxoft: the HTTP client must not follow redirects. Build it with HttpClient.Redirect.NEVER (the default).");
      }
      this.httpClient = httpClient;
      return this;
    }

    /** Where environment variables are read from. Tests only. */
    Builder env(Function<String, String> env) {
      this.env = env;
      return this;
    }

    /**
     * The client.
     *
     * @throws IllegalArgumentException when the key is missing or does not look like a Mailxoft
     *     key, or the base URL is not a full URL
     */
    public Mailxoft build() {
      return new Mailxoft(this);
    }
  }
}
