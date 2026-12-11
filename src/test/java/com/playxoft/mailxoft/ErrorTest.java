package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.MockApi.error;
import static com.playxoft.mailxoft.MockApi.json;
import static com.playxoft.mailxoft.MockApi.raw;
import static com.playxoft.mailxoft.MockApi.redirect;

import java.time.Duration;
import java.util.List;
import java.util.Map;

class ErrorTest {
  @TestCase
  void mapsAnApiErrorBody() throws Exception {
    try (MockApi api = new MockApi(json(422, "{'error':{'code':'validation_error','message':'to: Use you@example.com.',"
        + "'docs':'/docs/errors#validation_error','details':[{'path':'to','message':'Use you@example.com.'}]}}",
        "X-Request-Id", "req_123"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email()));
      assertEquals(422, e.getStatus());
      assertEquals(ErrorCode.VALIDATION_ERROR, e.getCode());
      assertEquals("to: Use you@example.com.", e.getMessage());
      assertEquals("/docs/errors#validation_error", e.getDocs());
      assertEquals("req_123", e.getRequestId());
      assertEquals(List.of(Map.of("path", "to", "message", "Use you@example.com.")), e.getDetails());
      assertEquals(null, e.getRetryAfter());
      assertEquals(1, api.calls.size(), "a 422 was retried");
    }
  }

  @TestCase
  void readsRetryAfterAndFallsBackToCfRay() throws Exception {
    try (MockApi api = new MockApi(error(429, "quota_exceeded_daily", "Retry-After", "3600", "cf-ray", "8f00-AMS"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email()));
      assertEquals(429, e.getStatus());
      assertEquals(Duration.ofHours(1), e.getRetryAfter());
      assertEquals("8f00-AMS", e.getRequestId());
      // An hour is too long to wait inside a request, so it was not retried.
      assertEquals(1, api.calls.size());
    }
  }

  @TestCase
  void doesNotRetryPlanAndStorageLimits() throws Exception {
    for (String code : new String[] {ErrorCode.PLAN_FEATURE_UNAVAILABLE, ErrorCode.PLAN_LIMIT_REACHED, ErrorCode.STORAGE_LIMIT_REACHED}) {
      try (MockApi api = new MockApi(error(403, code))) {
        MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email()));
        assertEquals(code, e.getCode());
        assertEquals("/docs/errors#" + code, e.getDocs());
        assertEquals(1, api.calls.size(), code + " was retried");
      }
    }
  }

  @TestCase
  void turnsANonJsonAnswerIntoUnexpectedResponse() throws Exception {
    try (MockApi api = new MockApi(raw(403, "<html>Forbidden</html>"), raw(200, "not json"), json(200, "{'created_at':'yesterday'}"))) {
      Mailxoft mailxoft = api.client();
      MailxoftException e = assertThrows(MailxoftException.class, () -> mailxoft.emails().get("em_1"));
      assertEquals(403, e.getStatus());
      assertEquals(ErrorCode.UNEXPECTED_RESPONSE, e.getCode());
      assertEquals("", e.getDocs());
      e = assertThrows(MailxoftException.class, () -> mailxoft.emails().get("em_1"));
      assertEquals(ErrorCode.UNEXPECTED_RESPONSE, e.getCode());
      // A success body of the wrong shape is unexpected too.
      e = assertThrows(MailxoftException.class, () -> mailxoft.emails().get("em_1"));
      assertEquals(ErrorCode.UNEXPECTED_RESPONSE, e.getCode());
    }
  }

  @TestCase
  void neverFollowsRedirects() throws Exception {
    // A followed 301 could turn the POST into a GET and "succeed" with an empty answer.
    try (MockApi api = new MockApi(redirect(301, "/v1/emails/elsewhere"), json(200, "{}"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email()));
      assertEquals(301, e.getStatus());
      assertEquals(ErrorCode.UNEXPECTED_RESPONSE, e.getCode());
      assertEquals(1, api.calls.size(), "the redirect was followed");
    }
    // A followed 307 would send the body, the key and the Idempotency-Key to another host.
    try (MockApi other = new MockApi(); MockApi api = new MockApi(redirect(307, other.url() + "/v1/emails"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email()));
      assertEquals(307, e.getStatus());
      assertEquals(ErrorCode.UNEXPECTED_RESPONSE, e.getCode());
      assertEquals(0, other.calls.size(), "the redirect was followed to another host");
    }
  }

  @TestCase
  void readsRetryAfterAsAnHttpDate() {
    Transport transport = new Transport(MockApi.KEY, "https://mail.example.com", null, Transport.DEFAULT_TIMEOUT, 2);
    transport.clock = java.time.Clock.fixed(java.time.Instant.parse("2026-12-08T10:00:00Z"), java.time.ZoneOffset.UTC);
    assertEquals(Duration.ofSeconds(30), transport.parseRetryAfter("Tue, 8 Dec 2026 10:00:30 GMT"));
    assertEquals(Duration.ofMillis(1500), transport.parseRetryAfter("1.5"));
    assertEquals(null, transport.parseRetryAfter("soon"));
  }
}
