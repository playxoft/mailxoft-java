package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertContains;
import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertFalse;
import static com.playxoft.mailxoft.Assert.assertNull;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.Assert.assertTrue;
import static com.playxoft.mailxoft.MockApi.json;
import static com.playxoft.mailxoft.MockApi.q;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

class ClientTest {
  static final String UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}";

  static SendEmailOptions email() {
    return SendEmailOptions.builder()
        .from("Acme <no-reply@example.com>")
        .to("you@example.com")
        .subject("Hello")
        .text("Hi there")
        .build();
  }

  @TestCase
  void sendsAnEmailWithAuthUserAgentJsonAndAnIdempotencyKey() throws Exception {
    try (MockApi api = new MockApi(json(200, "{'id':'em_1','status':'queued','warnings':['not verified']}"))) {
      SendEmailResponse sent = api.client().emails().send(SendEmailOptions.builder()
          .from("Acme <no-reply@example.com>")
          .to("you@example.com")
          .replyTo("support@example.com")
          .subject("Your invoice")
          .html("<p>Attached.</p>")
          .attachment(Attachment.of("invoice.txt", "hello".getBytes(StandardCharsets.UTF_8), "text/plain"))
          .tag("type", "billing")
          .trackOpens(false)
          .build());
      assertEquals("em_1", sent.getId());
      assertEquals("queued", sent.getStatus());
      assertEquals(List.of("not verified"), sent.getWarnings());

      MockApi.Call call = api.call(0);
      assertEquals("POST", call.method);
      assertEquals("/v1/emails", call.path);
      assertEquals("Bearer " + MockApi.KEY, call.header("Authorization"));
      assertEquals("application/json", call.header("Accept"));
      assertEquals("application/json", call.header("Content-Type"));
      assertEquals("mailxoft-java/" + Mailxoft.VERSION, call.header("User-Agent"));
      assertTrue(call.header("Idempotency-Key").matches(UUID_PATTERN), "a random UUID key: " + call.header("Idempotency-Key"));
      assertContains(call.body, "\"html\":\"<p>Attached.</p>\"");
      assertEquals(Json.parse(q("{'from':'Acme <no-reply@example.com>','to':['you@example.com'],'reply_to':['support@example.com'],"
          + "'subject':'Your invoice','html':'<p>Attached.</p>',"
          + "'attachments':[{'filename':'invoice.txt','content':'aGVsbG8=','content_type':'text/plain'}],"
          + "'tags':{'type':'billing'},'tracking':{'opens':false}}")), call.json());
    }
  }

  @TestCase
  void usesTheGivenIdempotencyKeyAndANewOnePerCallOtherwise() throws Exception {
    try (MockApi api = new MockApi()) {
      Mailxoft mailxoft = api.client();
      mailxoft.emails().send(email(), RequestOptions.idempotencyKey("receipt-1234"));
      mailxoft.emails().send(email());
      mailxoft.emails().send(email());
      assertEquals("receipt-1234", api.call(0).header("Idempotency-Key"));
      assertFalse(api.call(1).header("Idempotency-Key").equals(api.call(2).header("Idempotency-Key")), "two calls got the same key");
    }
  }

  @TestCase
  void sendsABatchAsAJsonArray() throws Exception {
    try (MockApi api = new MockApi(json(200, "{'data':[{'id':'em_1','status':'queued'},{'id':'em_2','status':'queued'}]}"))) {
      BatchSendResponse out = api.client().emails().batch(List.of(email(), email()));
      assertEquals("em_2", out.getData().get(1).getId());
      assertEquals("/v1/emails/batch", api.call(0).path);
      assertEquals(2, ((List<?>) api.call(0).json()).size());
      assertTrue(api.call(0).header("Idempotency-Key") != null, "a batch needs a key");
    }
  }

  @TestCase
  void decodesTimesNullsAndNestedObjects() throws Exception {
    try (MockApi api = new MockApi(json(200, "{'id':'em_1','status':'delivered','created_at':'2026-12-08T10:15:30.000Z',"
        + "'sent_at':null,'error':null,'html':null,'to':['you@example.com'],'tags':{'type':'auth'},"
        + "'tracking':{'opens':{'enabled':true,'count':3,'machine_count':1,'first_at':'2026-12-08T10:16:00.000Z','last_at':null},"
        + "'clicks':{'enabled':false,'count':0,'machine_count':0,'first_at':null,'last_at':null}},"
        + "'events':[{'id':'evt_1','type':'delivered','recipient':'you@example.com','data':{'smtp':'250'},'occurred_at':'2026-12-08T10:15:31.000Z'}]}"))) {
      EmailDetail email = api.client().emails().get("em_1");
      assertEquals(Instant.parse("2026-12-08T10:15:30Z"), email.getCreatedAt());
      assertNull(email.getSentAt(), "sent_at");
      assertNull(email.getError(), "error");
      assertNull(email.getHtml(), "html");
      assertEquals(List.of(), email.getCc());
      assertEquals("auth", email.getTags().get("type"));
      assertEquals(3, email.getTracking().getOpens().getCount());
      assertEquals(Instant.parse("2026-12-08T10:16:00Z"), email.getTracking().getOpens().getFirstAt());
      assertEquals("250", email.getEvents().get(0).getData().get("smtp"));
      assertEquals("GET", api.call(0).method);
      assertEquals("/v1/emails/em_1", api.call(0).path);
    }
  }

  @TestCase
  void sendsListFiltersAsQuery() throws Exception {
    try (MockApi api = new MockApi(json(200, "{'data':[{'id':'em_1'}],'next_cursor':'em_1'}"))) {
      Page<EmailSummary> page = api.client().emails().list(ListEmailsOptions.builder()
          .limit(10).status("bounced").opened(false).tag("type:auth").build());
      assertEquals(1, page.getData().size());
      assertEquals("em_1", page.getNextCursor());
      assertTrue(page.hasMore(), "hasMore");
      assertEquals("limit=10&status=bounced&opened=false&tag=type%3Aauth", api.call(0).query);
    }
  }

  @TestCase
  void reschedulesAndCancels() throws Exception {
    try (MockApi api = new MockApi(
        json(200, "{'id':'em_1','status':'scheduled','scheduled_at':'2026-12-24T03:30:00.000Z'}"),
        json(200, "{'id':'em_1','status':'canceled'}"))) {
      Mailxoft mailxoft = api.client();
      OffsetDateTime at = OffsetDateTime.of(2026, 12, 24, 9, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30));
      UpdateEmailResponse updated = mailxoft.emails().reschedule("em_1", at);
      assertEquals(at.toInstant(), updated.getScheduledAt());
      assertEquals("canceled", mailxoft.emails().cancel("em_1").getStatus());
      assertEquals("PATCH", api.call(0).method);
      assertEquals(q("{'scheduled_at':'2026-12-24T09:00:00+05:30'}"), api.call(0).body);
      assertEquals("DELETE", api.call(1).method);
      assertEquals("/v1/emails/em_1", api.call(1).path);
    }
  }

  @TestCase
  void callsTheOtpMagicLinkAndValidateRoutes() throws Exception {
    try (MockApi api = new MockApi(
        json(200, "{'id':'otp_1','expires_at':'2026-12-08T10:10:00.000Z','test_code':'123456'}"),
        json(200, "{'valid':false,'reason':'expired'}"),
        json(200, "{'id':'ml_1','expires_at':'2026-12-08T10:15:00.000Z','test_token':'tok'}"),
        json(200, "{'valid':true,'email':'you@example.com','purpose':'login'}"),
        json(200, "{'email':'you@example.com','valid':true,'reasons':[],'checks':{'syntax':true,'mx':null}}"))) {
      Mailxoft mailxoft = api.client();
      OtpSendResponse otp = mailxoft.otp().send(OtpSendOptions.builder()
          .email("you@example.com").purpose("login").from("Acme <no-reply@example.com>").build());
      assertEquals("123456", otp.getTestCode());
      assertFalse(mailxoft.otp().isValid(OtpVerifyOptions.builder().email("you@example.com").purpose("login").code("123456").build()), "verify");
      MagicLinkSendResponse link = mailxoft.magicLinks().send(MagicLinkSendOptions.builder()
          .email("you@example.com").purpose("login").redirectUrl("https://example.com/auth").from("Acme <no-reply@example.com>").build());
      assertEquals("tok", link.getTestToken());
      MagicLinkVerifyResponse checked = mailxoft.magicLinks().verify(MagicLinkVerifyOptions.builder().token("tok").build());
      assertEquals("you@example.com", checked.getEmail());
      ValidateEmailResponse validation = mailxoft.validate("you@example.com");
      assertTrue(validation.isValid(), "valid");
      assertNull(validation.getChecks().getMx(), "mx");

      String[] paths = {"/v1/otp/send", "/v1/otp/verify", "/v1/magic-links/send", "/v1/magic-links/verify", "/v1/validate"};
      for (int i = 0; i < paths.length; i++) {
        assertEquals("POST", api.call(i).method);
        assertEquals(paths[i], api.call(i).path);
      }
      // Sends carry a key so retries never send twice; verifies do not, so they are never retried.
      assertTrue(api.call(0).header("Idempotency-Key") != null && api.call(2).header("Idempotency-Key") != null, "send keys");
      assertNull(api.call(1).header("Idempotency-Key"), "otp verify key");
      assertNull(api.call(3).header("Idempotency-Key"), "magic link verify key");
      assertEquals(q("{'email':'you@example.com'}"), api.call(4).body);
    }
  }

  @TestCase
  void encodesIdsAndEmailsInPaths() throws Exception {
    try (MockApi api = new MockApi()) {
      Mailxoft mailxoft = api.client();
      mailxoft.contacts().get("you+news@example.com");
      mailxoft.audiences().removeContact("aud_1", "you+news@example.com");
      mailxoft.emails().get("em/1 2");
      assertEquals("/v1/contacts/you%2Bnews%40example.com", api.call(0).path);
      assertEquals("/v1/audiences/aud_1/contacts/you%2Bnews%40example.com", api.call(1).path);
      assertEquals("/v1/emails/em%2F1%202", api.call(2).path);
      assertThrows(IllegalArgumentException.class, () -> mailxoft.emails().get(""));
      assertThrows(IllegalArgumentException.class, () -> mailxoft.emails().get(null));
    }
  }

  @TestCase
  void clearsFieldsWithNullOnlyWhereTheApiAllowsIt() {
    UpdateBroadcastOptions update = UpdateBroadcastOptions.builder().templateId(null).html("<p>Hi</p>").name(null).build();
    assertEquals(q("{'template_id':null,'html':'<p>Hi</p>'}"), Json.write(update.body));
    UpdateContactOptions contact = UpdateContactOptions.builder().fields(null).firstName("Ada").build();
    assertEquals(q("{'fields':null,'first_name':'Ada'}"), Json.write(contact.body));
  }

  @TestCase
  void versionIsInTheChangelogAndPom() throws Exception {
    String changelog = new String(Files.readAllBytes(Paths.get("CHANGELOG.md")), StandardCharsets.UTF_8);
    assertContains(changelog, "## " + Mailxoft.VERSION);
    String pom = new String(Files.readAllBytes(Paths.get("pom.xml")), StandardCharsets.UTF_8);
    assertContains(pom, "<version>" + Mailxoft.VERSION + "</version>");
  }

  @TestCase
  void exceptionToStringNamesTheCode() throws Exception {
    try (MockApi api = new MockApi(MockApi.error(403, "domain_not_verified", "X-Request-Id", "req_1"))) {
      MailxoftException e = assertThrows(MailxoftException.class, () -> api.client().emails().send(email()));
      assertEquals("MailxoftException{status=403, code=domain_not_verified, message=Error domain_not_verified, requestId=req_1}", e.toString());
    }
  }
}
