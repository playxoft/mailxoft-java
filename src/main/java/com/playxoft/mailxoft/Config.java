package com.playxoft.mailxoft;

import java.net.URI;
import java.util.function.Function;

/** Where the client gets its API key and base URL: the builder, then the environment, then defaults. */
final class Config {
  private Config() {}

  private static final String[] KEY_PREFIXES = {"mx_live_", "mx_test_"};

  private static final String MISSING_KEY = "Mailxoft: no API key. Set the " + Mailxoft.API_KEY_ENV
      + " environment variable, or pass it: new Mailxoft(\"mx_live_...\"). "
      + "Create a key in the Mailxoft dashboard, under API keys.";

  /** An environment variable without surrounding spaces, or null when empty. */
  static String readEnv(Function<String, String> env, String name) {
    String value = env.apply(name);
    return value == null || value.trim().isEmpty() ? null : value.trim();
  }

  /** Why key cannot be a Mailxoft API key, or null when it looks fine. Never includes the key. */
  static String keyProblem(String key) {
    for (String prefix : KEY_PREFIXES) {
      if (key.startsWith(prefix)) {
        return null;
      }
    }
    String hint = "";
    if (key.regionMatches(true, 0, "bearer ", 0, 7)) {
      hint = " Leave out \"Bearer \": pass only the key.";
    } else if (key.startsWith("whsec_")) {
      hint = " This looks like a webhook signing secret, not an API key.";
    } else if (key.startsWith("\"") || key.startsWith("'")) {
      hint = " Remove the quotes around it.";
    }
    return "Mailxoft: the API key does not look right. Keys start with mx_live_ or mx_test_." + hint;
  }

  /** The given key, else MAILXOFT_API_KEY. Throws a clear error when it is missing or looks wrong. */
  static String resolveApiKey(String given, Function<String, String> env) {
    String key = given == null || given.trim().isEmpty() ? readEnv(env, Mailxoft.API_KEY_ENV) : given.trim();
    if (key == null) {
      throw new IllegalArgumentException(MISSING_KEY);
    }
    String problem = keyProblem(key);
    if (problem != null) {
      throw new IllegalArgumentException(problem);
    }
    return key;
  }

  /**
   * The given base URL, else MAILXOFT_API_URL, else the hosted Mailxoft. Accepts "https://host",
   * "https://host/" and "https://host/v1"; returns "https://host".
   *
   * <p>Plain http is only allowed for a local instance, so a typo never sends the API key in
   * cleartext. The errors never repeat the value: if the two environment variables were swapped, it
   * would be the API key.
   */
  static String resolveBaseUrl(String given, Function<String, String> env) {
    boolean fromBuilder = given != null && !given.trim().isEmpty();
    String value = fromBuilder ? given.trim() : readEnv(env, Mailxoft.API_URL_ENV);
    String source = fromBuilder ? "baseUrl" : Mailxoft.API_URL_ENV;
    if (value == null) {
      value = Mailxoft.DEFAULT_BASE_URL;
    }
    URI uri;
    try {
      uri = URI.create(value);
    } catch (IllegalArgumentException e) {
      uri = null;
    }
    String scheme = uri == null ? null : uri.getScheme();
    boolean https = "https".equalsIgnoreCase(scheme);
    boolean http = "http".equalsIgnoreCase(scheme);
    if (uri == null || uri.getHost() == null || !(https || http)) {
      throw new IllegalArgumentException("Mailxoft: the base URL (from " + source
          + ") is not a full URL. Use one like https://mail.example.com.");
    }
    if (http && !isLocalHost(uri.getHost())) {
      throw new IllegalArgumentException("Mailxoft: the base URL (from " + source
          + ") must use https. Plain http is only allowed for localhost, 127.0.0.1 and [::1].");
    }
    while (value.endsWith("/")) {
      value = value.substring(0, value.length() - 1);
    }
    return value.endsWith("/v1") ? value.substring(0, value.length() - 3) : value;
  }

  /** A host on this machine, where plain http is safe. */
  private static boolean isLocalHost(String host) {
    return host.equalsIgnoreCase("localhost") || host.equals("127.0.0.1") || host.equals("[::1]") || host.equals("::1");
  }
}
