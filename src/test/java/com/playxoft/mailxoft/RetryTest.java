package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.Assert.assertTrue;
import static com.playxoft.mailxoft.MockApi.drop;
import static com.playxoft.mailxoft.MockApi.error;
import static com.playxoft.mailxoft.MockApi.hang;
import static com.playxoft.mailxoft.MockApi.json;
import static com.playxoft.mailxoft.MockApi.stillRunning;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

class RetryTest {
  static final String SENT = "{'id':'em_1','status':'queued'}";

  @TestCase
  void waitsForRetryAfterOn429AndKeepsTheIdempotencyKey() throws Exception {
    try (MockApi api = new MockApi(error(429, "rate_limited", "Retry-After", "2"), json(200, SENT))) {
      api.client().emails().send(ClientTest.email());
      assertEquals(2, api.calls.size());
      assertEquals(List.of(2000L), api.sleeps);
      assertEquals(api.call(0).header("Idempotency-Key"), api.call(1).header("Idempotency-Key"));
    }
  }

  @TestCase
  void retries5xxWithExponentialBackoff() throws Exception {
    try (MockApi api = new MockApi(error(500, "internal_error"), error(502, "ses_error"), json(200, "{'id':'em_1'}"))) {
      assertEquals("em_1", api.client().emails().get("em_1").getId());
      // Waits are half the backoff with no jitter: 250 ms, then 500 ms.
      assertEquals(List.of(250L, 500L), api.sleeps);
    }
  }

  @TestCase
  void givesUpAfterMaxRetries() throws Exception {
    try (MockApi api = new MockApi(error(503, "internal_error"), error(503, "internal_error"), json(200, SENT))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client(b -> b.maxRetries(1)).emails().get("em_1"));
      assertEquals(503, e.getStatus());
      assertEquals(2, api.calls.size());
    }
  }

  @TestCase
  void doesNotRetryUnkeyedPosts() throws Exception {
    try (MockApi api = new MockApi(error(500, "internal_error"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().otp().verify(
          OtpVerifyOptions.builder().email("you@example.com").purpose("login").code("123456").build()));
      assertEquals(500, e.getStatus());
      assertEquals(1, api.calls.size(), "a verify was retried");
    }
    try (MockApi api = new MockApi(error(500, "internal_error"))) {
      assertThrows(MailxoftException.class, () -> api.client().broadcasts().send("bc_1"));
      assertEquals(1, api.calls.size(), "a broadcast send was retried");
    }
  }

  @TestCase
  void retriesKeyedSendsAndSafeCalls() throws Exception {
    Map<String, Consumer<Mailxoft>> cases = new LinkedHashMap<>();
    cases.put("otp send", m -> m.otp().send(OtpSendOptions.builder().email("you@example.com").purpose("login").from("Acme <no-reply@example.com>").build()));
    cases.put("magic link send", m -> m.magicLinks().send(MagicLinkSendOptions.builder().email("you@example.com").purpose("login").redirectUrl("https://example.com").from("Acme <no-reply@example.com>").build()));
    cases.put("validate", m -> m.validate("you@example.com"));
    cases.put("contact create", m -> m.contacts().create(CreateContactOptions.builder().email("you@example.com").build()));
    cases.put("contact unsubscribe", m -> m.contacts().unsubscribe("you@example.com"));
    cases.put("domain verify", m -> m.domains().verify("dom_1"));
    cases.put("template render", m -> m.templates().render("welcome"));
    cases.put("audience add", m -> m.audiences().addContacts("aud_1", AddAudienceContactsOptions.builder().emails("you@example.com").build()));
    cases.put("suppressions add", m -> m.suppressions().add(AddSuppressionsOptions.builder().emails("you@example.com").build()));
    cases.put("mark read", m -> m.inbound().emails().markRead("inm_1"));
    for (Map.Entry<String, Consumer<Mailxoft>> entry : cases.entrySet()) {
      try (MockApi api = new MockApi(error(500, "internal_error"), json(200, "{}"))) {
        entry.getValue().accept(api.client());
        assertEquals(2, api.calls.size(), entry.getKey());
        assertEquals(api.call(0).header("Idempotency-Key"), api.call(1).header("Idempotency-Key"), entry.getKey());
      }
    }
  }

  @TestCase
  void retriesNetworkErrors() throws Exception {
    try (MockApi api = new MockApi(drop(), json(200, SENT))) {
      api.client().emails().send(ClientTest.email());
      assertEquals(2, api.calls.size());
    }
    // A POST: the JDK client itself quietly retries a GET once when the connection drops.
    try (MockApi api = new MockApi(drop())) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client(b -> b.maxRetries(0)).emails().send(ClientTest.email()));
      assertEquals(0, e.getStatus());
      assertEquals(ErrorCode.NETWORK_ERROR, e.getCode());
      assertTrue(e.getCause() != null, "the cause is kept");
      assertEquals(1, api.calls.size());
    }
  }

  @TestCase
  void timesOutAndRetriesATimedOutGet() throws Exception {
    try (MockApi api = new MockApi(hang(2000))) {
      MailxoftException e = assertThrows(MailxoftException.class,
          () -> api.client(b -> b.timeout(Duration.ofMillis(100)).maxRetries(0)).emails().get("em_1"));
      assertEquals(0, e.getStatus());
      assertEquals(ErrorCode.TIMEOUT, e.getCode());
    }
    try (MockApi api = new MockApi(hang(2000), json(200, "{'id':'em_1'}"))) {
      assertEquals("em_1", api.client(b -> b.timeout(Duration.ofMillis(100))).emails().get("em_1").getId());
    }
  }

  @TestCase
  void waitsWhileTheFirstTryOfAKeyedSendIsStillRunning() throws Exception {
    try (MockApi api = new MockApi(drop(), stillRunning(), stillRunning(), json(200, SENT))) {
      api.client(b -> b.maxRetries(1)).emails().send(ClientTest.email());
      assertEquals(4, api.calls.size());
      for (MockApi.Call call : api.calls) {
        assertEquals(api.call(0).header("Idempotency-Key"), call.header("Idempotency-Key"));
      }
      // 250 ms after the network error, then the still-running backoff: 250 ms, then 500 ms.
      assertEquals(List.of(250L, 250L, 500L), api.sleeps);
    }
  }

  @TestCase
  void stopsWaitingOnStillRunningAfterABoundedNumberOfTries() throws Exception {
    List<MockApi.Responder> responders = new ArrayList<>();
    responders.add(drop());
    for (int i = 0; i < 11; i++) {
      responders.add(stillRunning());
    }
    try (MockApi api = new MockApi(responders.toArray(new MockApi.Responder[0]))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client(b -> b.maxRetries(1)).emails().send(ClientTest.email()));
      assertEquals(409, e.getStatus());
      assertEquals(ErrorCode.IDEMPOTENCY_CONFLICT, e.getCode());
      // The first try, one normal retry, then 10 more while it was still running.
      assertEquals(12, api.calls.size());
    }
  }

  @TestCase
  void doesNotWaitOnStillRunningWithoutALostAnswer() throws Exception {
    try (MockApi api = new MockApi(stillRunning())) {
      assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email(), RequestOptions.idempotencyKey("order-1")));
      assertEquals(1, api.calls.size());
    }
    try (MockApi api = new MockApi(drop(), error(409, "idempotency_conflict"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(ClientTest.email()));
      assertEquals(ErrorCode.IDEMPOTENCY_CONFLICT, e.getCode());
      assertEquals(2, api.calls.size(), "other conflicts must not be retried");
    }
  }

  @TestCase
  void aCancelWhoseAnswerWasLostChecksTheEmail() throws Exception {
    try (MockApi api = new MockApi(drop(), error(409, "email_not_cancelable"), json(200, "{'id':'em_1','status':'canceled'}"))) {
      assertEquals("canceled", api.client().emails().cancel("em_1").getStatus());
      List<String> methods = new ArrayList<>();
      for (MockApi.Call call : api.calls) {
        methods.add(call.method);
      }
      assertEquals(List.of("DELETE", "DELETE", "GET"), methods);
    }
    try (MockApi api = new MockApi(drop(), error(409, "email_not_cancelable"), json(200, "{'id':'em_1','status':'sent'}"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().cancel("em_1"));
      assertEquals(ErrorCode.EMAIL_NOT_CANCELABLE, e.getCode());
    }
    try (MockApi api = new MockApi(error(409, "email_not_cancelable"))) {
      assertThrows(MailxoftException.class, () -> api.client().emails().cancel("em_1"));
      assertEquals(1, api.calls.size(), "the email was looked up without a lost answer");
    }
  }

  @TestCase
  void aDeleteWhoseAnswerWasLostTreatsNotFoundAsDone() throws Exception {
    try (MockApi api = new MockApi(drop(), error(404, "not_found"))) {
      Deleted deleted = api.client().contacts().delete("you@example.com");
      assertEquals("you@example.com", deleted.getId());
      assertTrue(deleted.isDeleted(), "deleted");
    }
    try (MockApi api = new MockApi(drop(), error(404, "not_found"))) {
      DeleteDomainResponse deleted = api.client().domains().delete("dom_1");
      assertTrue(deleted.isDeleted(), "domain deleted");
    }
    try (MockApi api = new MockApi(error(404, "not_found"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().contacts().delete("you@example.com"));
      assertEquals(ErrorCode.NOT_FOUND, e.getCode());
    }
  }

  @TestCase
  void anInterruptedWaitStopsRetrying() throws Exception {
    try (MockApi api = new MockApi(error(500, "internal_error"), json(200, "{}"))) {
      Mailxoft mailxoft = api.client();
      mailxoft.transport.sleeper = millis -> {
        throw new InterruptedException();
      };
      MailxoftException e = assertThrows(MailxoftException.class, () -> mailxoft.emails().get("em_1"));
      assertEquals(500, e.getStatus());
      assertTrue(Thread.interrupted(), "the interrupt flag is kept");
      assertEquals(1, api.calls.size());
    }
  }
}
