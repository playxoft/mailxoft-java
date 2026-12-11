package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertContains;
import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertNull;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.Assert.assertTrue;
import static com.playxoft.mailxoft.MockApi.q;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

class WebhookTest {
  static final String SECRET = "whsec_test_secret";
  static final String DELIVERED = q("{'id':'evt_01','type':'email.delivered','created_at':'2026-12-08T10:15:30.000Z',"
      + "'data':{'email_id':'em_01','from':'Acme <no-reply@example.com>','to':['you@example.com'],'subject':'Hi','tags':{},'smtp_response':'250 OK'}}");

  static long now() {
    return Instant.now().getEpochSecond();
  }

  /** A Mailxoft-Signature header, made the way the server does. */
  static String sign(String payload, long timestamp, String secret) {
    return "t=" + timestamp + ",v1=" + WebhookVerifier.sign(secret, timestamp, payload.getBytes(StandardCharsets.UTF_8));
  }

  static String failure(String payload, String header) {
    return assertThrows(MailxoftWebhookException.class, () -> WebhookVerifier.verify(payload, header, SECRET)).getCode();
  }

  @TestCase
  void returnsTheTypedEvent() {
    WebhookEvent event = WebhookVerifier.verify(DELIVERED, sign(DELIVERED, now(), SECRET), SECRET);
    assertEquals("evt_01", event.getId());
    assertEquals(WebhookEvent.EMAIL_DELIVERED, event.getType());
    assertEquals(Instant.parse("2026-12-08T10:15:30Z"), event.getCreatedAt());
    assertEquals("em_01", event.getEmailData().getEmailId());
    assertEquals("250 OK", event.getEmailData().getSmtpResponse());
    assertNull(event.getReceivedData(), "received data");
    assertEquals("em_01", event.getData().get("email_id"));
  }

  @TestCase
  void typesEveryKindOfData() {
    String opened = q("{'id':'evt_02','type':'email.opened','created_at':'2026-12-08T10:20:00.000Z','data':{'email_id':'em_01','from':'a@example.com','to':[],"
        + "'subject':'Hi','tags':{},'open':{'at':'2026-12-08T10:20:00.000Z','user_agent':'Mozilla/5.0','machine':true},"
        + "'tracking':{'opens':{'enabled':true,'count':3,'machine_count':1,'first_at':'2026-12-08T10:16:00.000Z','last_at':'2026-12-08T10:20:00.000Z'},"
        + "'clicks':{'enabled':true,'count':0,'machine_count':0,'first_at':null,'last_at':null}}}}");
    String received = q("{'id':'evt_03','type':'email.received','created_at':'2026-12-08T10:00:00.000Z','data':{'id':'inm_01',"
        + "'from':'Sender <sender@example.org>','to':['support@inbound.example.com'],'cc':[],'subject':'Help','text':'Hello','html':null,"
        + "'html_url':'https://mail.example.com/files/x','attachments':[{'filename':'invoice.pdf','content_type':'application/pdf','size':48213,"
        + "'url':'https://mail.example.com/files/y'}],'spam_verdict':'pass','virus_verdict':null,'received_at':'2026-12-08T10:00:00.000Z'}}");
    String unsubscribed = q("{'id':'evt_04','type':'contact.unsubscribed','created_at':'2026-12-08T10:20:00.000Z','data':{'contact_id':'con_01',"
        + "'email':'you@example.com','audience_id':null,'broadcast_id':'bc_01','email_id':null,'source':'one_click'}}");

    WebhookEvent event = WebhookVerifier.verify(opened, sign(opened, now(), SECRET), SECRET);
    assertTrue(event.getEmailData().getOpen().isMachine(), "machine open");
    assertEquals(3, event.getEmailData().getTracking().getOpens().getCount());
    assertNull(event.getEmailData().getTracking().getClicks().getFirstAt(), "first click");

    event = WebhookVerifier.verify(received, sign(received, now(), SECRET), SECRET);
    assertEquals("inm_01", event.getReceivedData().getId());
    assertNull(event.getReceivedData().getHtml(), "html");
    assertEquals(48213L, event.getReceivedData().getAttachments().get(0).getSize());
    assertNull(event.getEmailData(), "email data");

    event = WebhookVerifier.verify(unsubscribed, sign(unsubscribed, now(), SECRET), SECRET);
    assertEquals("one_click", event.getUnsubscribedData().getSource());
    assertNull(event.getUnsubscribedData().getAudienceId(), "audience");
  }

  @TestCase
  void readsTheHeaderFromAMapInAnyCaseAndAcceptsBytes() throws Exception {
    String header = sign(DELIVERED, now(), SECRET);
    assertEquals("evt_01", WebhookVerifier.verify(DELIVERED, Map.of("mailxoft-signature", List.of(header)), SECRET).getId());
    assertEquals("evt_01", WebhookVerifier.verify(DELIVERED.getBytes(StandardCharsets.UTF_8), header, SECRET).getId());
    try (MockApi api = new MockApi()) {
      assertEquals("evt_01", api.client().webhooks().verify(DELIVERED, header, SECRET).getId());
    }
  }

  @TestCase
  void verifiesNonAsciiBodiesAsBytes() {
    String payload = DELIVERED.replace("'Hi'".replace('\'', '"'), "\"Caf\u00e9 \u2713\"");
    byte[] body = payload.getBytes(StandardCharsets.UTF_8);
    String header = sign(payload, now(), SECRET);
    WebhookEvent event = WebhookVerifier.verify(body, Map.of("Mailxoft-Signature", header), SECRET);
    assertEquals("Caf\u00e9 \u2713", event.getEmailData().getSubject());
    // The same bytes read as ISO-8859-1 (a servlet's default getReader()) no longer match.
    String misread = new String(body, StandardCharsets.ISO_8859_1);
    assertEquals(MailxoftWebhookException.INVALID_SIGNATURE, failure(misread, header));
  }

  @TestCase
  void acceptsAnyMatchingV1() {
    long t = now();
    String good = sign(DELIVERED, t, SECRET);
    String header = sign(DELIVERED, t, "whsec_other") + ",v1=" + good.split("v1=")[1];
    assertEquals("evt_01", WebhookVerifier.verify(DELIVERED, header, SECRET).getId());
  }

  @TestCase
  void refusesRequestsThatAreNotFromMailxoft() {
    long t = now();
    String notAnEvent = "{\"hello\":\"world\"}";
    assertEquals(MailxoftWebhookException.INVALID_SIGNATURE, failure(DELIVERED, sign(DELIVERED, t, "whsec_other")));
    assertEquals(MailxoftWebhookException.INVALID_SIGNATURE, failure(DELIVERED.replace("em_01", "em_02"), sign(DELIVERED, t, SECRET)));
    assertEquals(MailxoftWebhookException.TIMESTAMP_OUT_OF_RANGE, failure(DELIVERED, sign(DELIVERED, t - 301, SECRET)));
    assertEquals(MailxoftWebhookException.TIMESTAMP_OUT_OF_RANGE, failure(DELIVERED, sign(DELIVERED, t + 301, SECRET)));
    assertEquals(MailxoftWebhookException.MISSING_SIGNATURE, failure(DELIVERED, null));
    assertEquals(MailxoftWebhookException.MISSING_SIGNATURE, failure(DELIVERED, " "));
    assertEquals(MailxoftWebhookException.INVALID_SIGNATURE, failure(DELIVERED, "t=abc,v1=xyz"));
    assertEquals(MailxoftWebhookException.INVALID_SIGNATURE, failure(DELIVERED, "t=" + t));
    assertEquals(MailxoftWebhookException.INVALID_PAYLOAD, failure(notAnEvent, sign(notAnEvent, t, SECRET)));
    assertEquals(MailxoftWebhookException.INVALID_PAYLOAD, failure("hello", sign("hello", t, SECRET)));
  }

  @TestCase
  void takesAToleranceAndNeedsASecret() {
    long old = now() - 600;
    byte[] body = DELIVERED.getBytes(StandardCharsets.UTF_8);
    assertEquals("evt_01", WebhookVerifier.verify(body, sign(DELIVERED, old, SECRET), SECRET, Duration.ofMinutes(15)).getId());
    Clock fixed = Clock.fixed(Instant.ofEpochSecond(1_796_000_000L), ZoneOffset.UTC);
    assertEquals("evt_01", WebhookVerifier.verify(body, sign(DELIVERED, 1_796_000_000L, SECRET), SECRET, WebhookVerifier.DEFAULT_TOLERANCE, fixed).getId());
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
        () -> WebhookVerifier.verify(DELIVERED, sign(DELIVERED, now(), SECRET), ""));
    assertContains(e.getMessage(), "secret is required");
  }
}
