package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertContains;
import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertFalse;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.Assert.assertTrue;

import java.util.Map;

class ConfigTest {
  @TestCase
  void readsTheKeyAndUrlFromTheEnvironment() throws Exception {
    try (MockApi api = new MockApi()) {
      Map<String, String> env = Map.of(Mailxoft.API_KEY_ENV, " mx_live_from_env ", Mailxoft.API_URL_ENV, api.url() + "/v1/");
      Mailxoft mailxoft = Mailxoft.builder().env(env::get).build();
      mailxoft.domains().get("dom_1");
      assertEquals("Bearer mx_live_from_env", api.call(0).header("Authorization"));
      assertEquals("/v1/domains/dom_1", api.call(0).path);
    }
  }

  @TestCase
  void defaultsToTheHostedMailxoft() {
    Mailxoft mailxoft = Mailxoft.builder().env(Map.of(Mailxoft.API_KEY_ENV, "mx_test_abc")::get).build();
    assertEquals("https://mail.playxoft.com", Mailxoft.DEFAULT_BASE_URL);
    assertEquals(Mailxoft.DEFAULT_BASE_URL, mailxoft.transport.baseUrl);
    assertEquals(Transport.DEFAULT_TIMEOUT, mailxoft.transport.timeout);
    assertEquals(2, mailxoft.transport.maxRetries);
  }

  @TestCase
  void noArgumentConstructorReadsTheRealEnvironment() {
    // scripts/test.sh and the Maven build set MAILXOFT_API_KEY to a test key for this test.
    String key = System.getenv(Mailxoft.API_KEY_ENV);
    if (key == null || key.trim().isEmpty()) {
      IllegalArgumentException e = assertThrows(IllegalArgumentException.class, Mailxoft::new);
      assertContains(e.getMessage(), "no API key");
    } else if (Config.keyProblem(key.trim()) == null) {
      assertEquals(key.trim(), new Mailxoft().transport.apiKey);
    }
  }

  @TestCase
  void argumentsWinOverTheEnvironment() {
    Map<String, String> env = Map.of(Mailxoft.API_KEY_ENV, "mx_live_env", Mailxoft.API_URL_ENV, "https://env.example.com");
    Mailxoft mailxoft = Mailxoft.builder().apiKey("mx_test_arg").baseUrl("https://mail.example.com/").env(env::get).build();
    assertEquals("mx_test_arg", mailxoft.transport.apiKey);
    assertEquals("https://mail.example.com", mailxoft.transport.baseUrl);
  }

  @TestCase
  void baseUrlAcceptsATrailingSlashOrV1() {
    for (String given : new String[] {"https://mail.example.com", "https://mail.example.com/", "https://mail.example.com/v1", "https://mail.example.com/v1/"}) {
      assertEquals("https://mail.example.com", Config.resolveBaseUrl(given, name -> null), given);
    }
  }

  @TestCase
  void explainsAMissingKey() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
        () -> Mailxoft.builder().env(name -> "  ").build());
    assertTrue(e.getMessage().startsWith("Mailxoft: no API key. Set the MAILXOFT_API_KEY environment variable"), e.getMessage());
  }

  @TestCase
  void explainsAKeyThatDoesNotLookRightWithoutEchoingIt() {
    Map<String, String> cases = Map.of(
        "sk_live_super_secret_value", "Keys start with mx_live_ or mx_test_.",
        "Bearer mx_live_secret_value", "Leave out \"Bearer \"",
        "whsec_secret_value", "webhook signing secret",
        "\"mx_live_secret_value\"", "Remove the quotes");
    for (Map.Entry<String, String> entry : cases.entrySet()) {
      IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Mailxoft(entry.getKey()));
      assertContains(e.getMessage(), "does not look right");
      assertContains(e.getMessage(), entry.getValue());
      assertFalse(e.getMessage().contains("secret_value"), "the key leaked into the message: " + e.getMessage());
    }
  }

  @TestCase
  void explainsABaseUrlThatIsNotAFullUrl() {
    for (String given : new String[] {"mail.example.com", "ftp://mail.example.com", "not a url"}) {
      IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
          () -> Mailxoft.builder().apiKey(MockApi.KEY).baseUrl(given).build());
      assertContains(e.getMessage(), "is not a full URL. Use one like https://mail.example.com.");
    }
  }

  @TestCase
  void allowsPlainHttpOnlyForLocalhost() {
    for (String local : new String[] {"http://localhost:8787", "http://LOCALHOST", "http://127.0.0.1:8787/v1", "http://[::1]:8787"}) {
      Config.resolveBaseUrl(local, name -> null);
    }
    for (String remote : new String[] {"http://mail.example.com", "http://10.0.0.5", "HTTP://mail.example.com"}) {
      IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
          () -> Mailxoft.builder().apiKey(MockApi.KEY).baseUrl(remote).build());
      assertContains(e.getMessage(), "must use https. Plain http is only allowed for localhost, 127.0.0.1 and [::1].");
    }
  }

  @TestCase
  void neverEchoesABadBaseUrl() {
    // With the two variables swapped, the "URL" is the API key.
    Map<String, String> swapped = Map.of(Mailxoft.API_KEY_ENV, "mx_live_key", Mailxoft.API_URL_ENV, "mx_live_super_secret_value");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Mailxoft.builder().env(swapped::get).build());
    assertContains(e.getMessage(), "(from MAILXOFT_API_URL)");
    assertFalse(e.getMessage().contains("secret_value"), e.getMessage());
    e = assertThrows(IllegalArgumentException.class,
        () -> Mailxoft.builder().apiKey(MockApi.KEY).baseUrl("http://mail.example.com/?key=mx_live_super_secret_value").build());
    assertFalse(e.getMessage().contains("secret_value"), e.getMessage());
  }

  @TestCase
  void refusesAnHttpClientThatFollowsRedirects() {
    java.net.http.HttpClient following = java.net.http.HttpClient.newBuilder()
        .followRedirects(java.net.http.HttpClient.Redirect.NORMAL).build();
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Mailxoft.builder().httpClient(following));
    assertContains(e.getMessage(), "must not follow redirects");
    Mailxoft.builder().httpClient(java.net.http.HttpClient.newHttpClient());
  }

  @TestCase
  void refusesBadSettings() {
    assertThrows(IllegalArgumentException.class, () -> Mailxoft.builder().maxRetries(-1));
    assertThrows(IllegalArgumentException.class, () -> Mailxoft.builder().timeout(java.time.Duration.ZERO));
    assertThrows(IllegalArgumentException.class, () -> RequestOptions.idempotencyKey(""));
  }
}
