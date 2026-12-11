package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertNull;
import static com.playxoft.mailxoft.Assert.assertTrue;
import static com.playxoft.mailxoft.MockApi.json;
import static com.playxoft.mailxoft.MockApi.q;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** One call per operation of https://mail.playxoft.com/v1/openapi.json. */
class OperationsTest {
  static final List<String> OPERATIONS = Arrays.asList(
      "POST /v1/emails", "GET /v1/emails", "POST /v1/emails/batch", "GET /v1/emails/{id}",
      "DELETE /v1/emails/{id}", "PATCH /v1/emails/{id}", "GET /v1/emails/{id}/opens", "GET /v1/emails/{id}/clicks",
      "POST /v1/otp/send", "POST /v1/otp/verify", "POST /v1/magic-links/send", "POST /v1/magic-links/verify",
      "POST /v1/validate", "GET /v1/analytics",
      "GET /v1/domains", "POST /v1/domains", "GET /v1/domains/{id}", "DELETE /v1/domains/{id}",
      "POST /v1/domains/{id}/verify", "POST /v1/domains/{id}/auto-dns",
      "GET /v1/templates", "POST /v1/templates", "GET /v1/templates/{id}", "PATCH /v1/templates/{id}",
      "DELETE /v1/templates/{id}", "POST /v1/templates/{id}/render",
      "GET /v1/audiences", "POST /v1/audiences", "GET /v1/audiences/{id}", "PATCH /v1/audiences/{id}",
      "DELETE /v1/audiences/{id}", "POST /v1/audiences/{id}/contacts", "DELETE /v1/audiences/{id}/contacts/{contact_id}",
      "GET /v1/contacts", "POST /v1/contacts", "POST /v1/contacts/bulk", "GET /v1/contacts/{id}",
      "PATCH /v1/contacts/{id}", "DELETE /v1/contacts/{id}", "POST /v1/contacts/{id}/unsubscribe",
      "POST /v1/contacts/{id}/resubscribe",
      "GET /v1/broadcasts", "POST /v1/broadcasts", "GET /v1/broadcasts/{id}", "PATCH /v1/broadcasts/{id}",
      "DELETE /v1/broadcasts/{id}", "POST /v1/broadcasts/{id}/send", "POST /v1/broadcasts/{id}/cancel",
      "GET /v1/webhooks", "POST /v1/webhooks", "GET /v1/webhooks/{id}", "PATCH /v1/webhooks/{id}",
      "DELETE /v1/webhooks/{id}", "POST /v1/webhooks/{id}/rotate-secret", "POST /v1/webhooks/{id}/test",
      "GET /v1/webhooks/{id}/deliveries", "GET /v1/webhooks/{id}/deliveries/{delivery_id}",
      "POST /v1/webhooks/{id}/deliveries/{delivery_id}/retry",
      "GET /v1/suppressions", "POST /v1/suppressions", "GET /v1/suppressions/{id}", "DELETE /v1/suppressions/{id}",
      "GET /v1/inbound/addresses", "POST /v1/inbound/addresses", "GET /v1/inbound/addresses/{id}",
      "PATCH /v1/inbound/addresses/{id}", "DELETE /v1/inbound/addresses/{id}",
      "GET /v1/inbound/emails", "GET /v1/inbound/emails/{id}", "POST /v1/inbound/emails/{id}/read");

  /** One operation: the call, and the request it must send. */
  static final class Case {
    final String op;
    final Consumer<Mailxoft> call;
    final String method;
    final String path;
    final String query;
    /** JSON with single quotes, or null for no body. */
    final String body;

    Case(String op, Consumer<Mailxoft> call, String method, String path, String query, String body) {
      this.op = op;
      this.call = call;
      this.method = method;
      this.path = path;
      this.query = query;
      this.body = body;
    }
  }

  static final String FROM = "Acme <no-reply@example.com>";

  static List<Case> cases() {
    Instant at = Instant.parse("2026-12-24T09:00:00Z");
    List<Case> c = new ArrayList<>();
    // Emails, OTP, magic links, validation and analytics.
    c.add(new Case("POST /v1/emails", m -> m.emails().send(ClientTest.email()), "POST", "/v1/emails", "",
        "{'from':'Acme <no-reply@example.com>','to':['you@example.com'],'subject':'Hello','text':'Hi there'}"));
    c.add(new Case("GET /v1/emails", m -> m.emails().list(ListEmailsOptions.builder().clicked(true).build()), "GET", "/v1/emails", "clicked=true", null));
    c.add(new Case("POST /v1/emails/batch", m -> m.emails().batch(List.of(ClientTest.email())), "POST", "/v1/emails/batch", "",
        "[{'from':'Acme <no-reply@example.com>','to':['you@example.com'],'subject':'Hello','text':'Hi there'}]"));
    c.add(new Case("GET /v1/emails/{id}", m -> m.emails().get("em_1"), "GET", "/v1/emails/em_1", "", null));
    c.add(new Case("DELETE /v1/emails/{id}", m -> m.emails().cancel("em_1"), "DELETE", "/v1/emails/em_1", "", null));
    c.add(new Case("PATCH /v1/emails/{id}", m -> m.emails().reschedule("em_1", at), "PATCH", "/v1/emails/em_1", "",
        "{'scheduled_at':'2026-12-24T09:00:00Z'}"));
    c.add(new Case("GET /v1/emails/{id}/opens", m -> m.emails().opens("em_1", ListOptions.builder().limit(5).build()), "GET", "/v1/emails/em_1/opens", "limit=5", null));
    c.add(new Case("GET /v1/emails/{id}/clicks", m -> m.emails().clicks("em_1", ListOptions.builder().cursor("c1").build()), "GET", "/v1/emails/em_1/clicks", "cursor=c1", null));
    c.add(new Case("POST /v1/otp/send", m -> m.otp().send(OtpSendOptions.builder().email("you@example.com").purpose("login").length(8).from(FROM).build()),
        "POST", "/v1/otp/send", "", "{'email':'you@example.com','purpose':'login','length':8,'from':'Acme <no-reply@example.com>'}"));
    c.add(new Case("POST /v1/otp/verify", m -> m.otp().verify(OtpVerifyOptions.builder().email("you@example.com").purpose("login").code("123456").build()),
        "POST", "/v1/otp/verify", "", "{'email':'you@example.com','purpose':'login','code':'123456'}"));
    c.add(new Case("POST /v1/magic-links/send", m -> m.magicLinks().send(MagicLinkSendOptions.builder().email("you@example.com").purpose("login")
        .redirectUrl("https://example.com/auth").from(FROM).build()),
        "POST", "/v1/magic-links/send", "", "{'email':'you@example.com','purpose':'login','redirect_url':'https://example.com/auth','from':'Acme <no-reply@example.com>'}"));
    c.add(new Case("POST /v1/magic-links/verify", m -> m.magicLinks().verify(MagicLinkVerifyOptions.builder().token("tok").purpose("login").build()),
        "POST", "/v1/magic-links/verify", "", "{'token':'tok','purpose':'login'}"));
    c.add(new Case("POST /v1/validate", m -> m.validate("you@example.com"), "POST", "/v1/validate", "", "{'email':'you@example.com'}"));
    c.add(new Case("GET /v1/analytics", m -> m.analytics().get(AnalyticsOptions.builder().from("2026-12-01").groupBy("day").build()),
        "GET", "/v1/analytics", "from=2026-12-01&group_by=day", null));

    // Domains.
    c.add(new Case("GET /v1/domains", m -> m.domains().list(), "GET", "/v1/domains", "", null));
    c.add(new Case("POST /v1/domains", m -> m.domains().create("example.com"), "POST", "/v1/domains", "", "{'name':'example.com'}"));
    c.add(new Case("GET /v1/domains/{id}", m -> m.domains().get("dom_1"), "GET", "/v1/domains/dom_1", "", null));
    c.add(new Case("DELETE /v1/domains/{id}", m -> m.domains().delete("dom_1"), "DELETE", "/v1/domains/dom_1", "", null));
    c.add(new Case("POST /v1/domains/{id}/verify", m -> m.domains().verify("dom_1"), "POST", "/v1/domains/dom_1/verify", "", null));
    c.add(new Case("POST /v1/domains/{id}/auto-dns", m -> m.domains().autoDns("dom_1"), "POST", "/v1/domains/dom_1/auto-dns", "", null));

    // Templates.
    c.add(new Case("GET /v1/templates", m -> m.templates().list(ListOptions.builder().limit(2).build()), "GET", "/v1/templates", "limit=2", null));
    c.add(new Case("POST /v1/templates", m -> m.templates().create(CreateTemplateOptions.builder().name("Welcome").subject("Hi {{name}}").html("<p>Hi</p>").build()),
        "POST", "/v1/templates", "", "{'name':'Welcome','subject':'Hi {{name}}','html':'<p>Hi</p>'}"));
    c.add(new Case("GET /v1/templates/{id}", m -> m.templates().get("welcome"), "GET", "/v1/templates/welcome", "", null));
    c.add(new Case("PATCH /v1/templates/{id}", m -> m.templates().update("welcome", UpdateTemplateOptions.builder().text(null).baseVersion(3).build()),
        "PATCH", "/v1/templates/welcome", "", "{'text':null,'base_version':3}"));
    c.add(new Case("DELETE /v1/templates/{id}", m -> m.templates().delete("welcome"), "DELETE", "/v1/templates/welcome", "", null));
    c.add(new Case("POST /v1/templates/{id}/render", m -> m.templates().render("welcome", RenderTemplateOptions.builder().variable("name", "Ada").build()),
        "POST", "/v1/templates/welcome/render", "", "{'variables':{'name':'Ada'}}"));

    // Audiences.
    c.add(new Case("GET /v1/audiences", m -> m.audiences().list(), "GET", "/v1/audiences", "", null));
    c.add(new Case("POST /v1/audiences", m -> m.audiences().create("Newsletter"), "POST", "/v1/audiences", "", "{'name':'Newsletter'}"));
    c.add(new Case("GET /v1/audiences/{id}", m -> m.audiences().get("aud_1"), "GET", "/v1/audiences/aud_1", "", null));
    c.add(new Case("PATCH /v1/audiences/{id}", m -> m.audiences().update("aud_1", UpdateAudienceOptions.builder().description(null).build()),
        "PATCH", "/v1/audiences/aud_1", "", "{'description':null}"));
    c.add(new Case("DELETE /v1/audiences/{id}", m -> m.audiences().delete("aud_1"), "DELETE", "/v1/audiences/aud_1", "", null));
    c.add(new Case("POST /v1/audiences/{id}/contacts", m -> m.audiences().addContacts("aud_1", AddAudienceContactsOptions.builder().emails("you@example.com").build()),
        "POST", "/v1/audiences/aud_1/contacts", "", "{'emails':['you@example.com']}"));
    c.add(new Case("DELETE /v1/audiences/{id}/contacts/{contact_id}", m -> m.audiences().removeContact("aud_1", "con_1"),
        "DELETE", "/v1/audiences/aud_1/contacts/con_1", "", null));

    // Contacts.
    c.add(new Case("GET /v1/contacts", m -> m.contacts().list(ListContactsOptions.builder().audienceId("aud_1").status("subscribed").q("ada").build()),
        "GET", "/v1/contacts", "audience_id=aud_1&status=subscribed&q=ada", null));
    c.add(new Case("POST /v1/contacts", m -> m.contacts().create(CreateContactOptions.builder().email("you@example.com").firstName("Ada").audienceIds("aud_1").build()),
        "POST", "/v1/contacts", "", "{'email':'you@example.com','first_name':'Ada','audience_ids':['aud_1']}"));
    c.add(new Case("POST /v1/contacts/bulk", m -> m.contacts().bulk(BulkContactsOptions.builder()
        .contact(ContactInput.builder().email("you@example.com").field("plan", "pro").build()).onDuplicate("skip").build()),
        "POST", "/v1/contacts/bulk", "", "{'contacts':[{'email':'you@example.com','fields':{'plan':'pro'}}],'on_duplicate':'skip'}"));
    c.add(new Case("GET /v1/contacts/{id}", m -> m.contacts().get("con_1"), "GET", "/v1/contacts/con_1", "", null));
    c.add(new Case("PATCH /v1/contacts/{id}", m -> m.contacts().update("con_1", UpdateContactOptions.builder().firstName("Ada").fields(null).build()),
        "PATCH", "/v1/contacts/con_1", "", "{'first_name':'Ada','fields':null}"));
    c.add(new Case("DELETE /v1/contacts/{id}", m -> m.contacts().delete("con_1"), "DELETE", "/v1/contacts/con_1", "", null));
    c.add(new Case("POST /v1/contacts/{id}/unsubscribe", m -> m.contacts().unsubscribe("con_1", "aud_1"),
        "POST", "/v1/contacts/con_1/unsubscribe", "", "{'audience_id':'aud_1'}"));
    c.add(new Case("POST /v1/contacts/{id}/resubscribe", m -> m.contacts().resubscribe("con_1"), "POST", "/v1/contacts/con_1/resubscribe", "", "{}"));

    // Broadcasts.
    c.add(new Case("GET /v1/broadcasts", m -> m.broadcasts().list(), "GET", "/v1/broadcasts", "", null));
    c.add(new Case("POST /v1/broadcasts", m -> m.broadcasts().create(CreateBroadcastOptions.builder().name("December news").audienceId("aud_1").trackClicks(false).build()),
        "POST", "/v1/broadcasts", "", "{'name':'December news','audience_id':'aud_1','tracking':{'clicks':false}}"));
    c.add(new Case("GET /v1/broadcasts/{id}", m -> m.broadcasts().get("bc_1"), "GET", "/v1/broadcasts/bc_1", "", null));
    c.add(new Case("PATCH /v1/broadcasts/{id}", m -> m.broadcasts().update("bc_1", UpdateBroadcastOptions.builder()
        .templateId(null).html("<p>Hi</p>").replyTo("you@example.com").build()),
        "PATCH", "/v1/broadcasts/bc_1", "", "{'template_id':null,'html':'<p>Hi</p>','reply_to':['you@example.com']}"));
    c.add(new Case("DELETE /v1/broadcasts/{id}", m -> m.broadcasts().delete("bc_1"), "DELETE", "/v1/broadcasts/bc_1", "", null));
    c.add(new Case("POST /v1/broadcasts/{id}/send", m -> m.broadcasts().schedule("bc_1", at), "POST", "/v1/broadcasts/bc_1/send", "",
        "{'scheduled_at':'2026-12-24T09:00:00Z'}"));
    c.add(new Case("POST /v1/broadcasts/{id}/cancel", m -> m.broadcasts().cancel("bc_1"), "POST", "/v1/broadcasts/bc_1/cancel", "", null));

    // Webhook endpoints.
    c.add(new Case("GET /v1/webhooks", m -> m.webhooks().list(), "GET", "/v1/webhooks", "", null));
    c.add(new Case("POST /v1/webhooks", m -> m.webhooks().create(CreateWebhookOptions.builder().url("https://example.com/hooks").events(WebhookEvent.EMAIL_BOUNCED).build()),
        "POST", "/v1/webhooks", "", "{'url':'https://example.com/hooks','events':['email.bounced']}"));
    c.add(new Case("GET /v1/webhooks/{id}", m -> m.webhooks().get("whe_1"), "GET", "/v1/webhooks/whe_1", "", null));
    c.add(new Case("PATCH /v1/webhooks/{id}", m -> m.webhooks().update("whe_1", UpdateWebhookOptions.builder().enabled(false).build()),
        "PATCH", "/v1/webhooks/whe_1", "", "{'enabled':false}"));
    c.add(new Case("DELETE /v1/webhooks/{id}", m -> m.webhooks().delete("whe_1"), "DELETE", "/v1/webhooks/whe_1", "", null));
    c.add(new Case("POST /v1/webhooks/{id}/rotate-secret", m -> m.webhooks().rotateSecret("whe_1"), "POST", "/v1/webhooks/whe_1/rotate-secret", "", null));
    c.add(new Case("POST /v1/webhooks/{id}/test", m -> m.webhooks().test("whe_1"), "POST", "/v1/webhooks/whe_1/test", "", null));
    c.add(new Case("GET /v1/webhooks/{id}/deliveries", m -> m.webhooks().deliveries("whe_1", ListDeliveriesOptions.builder().status("failed").build()),
        "GET", "/v1/webhooks/whe_1/deliveries", "status=failed", null));
    c.add(new Case("GET /v1/webhooks/{id}/deliveries/{delivery_id}", m -> m.webhooks().delivery("whe_1", "whd_1"),
        "GET", "/v1/webhooks/whe_1/deliveries/whd_1", "", null));
    c.add(new Case("POST /v1/webhooks/{id}/deliveries/{delivery_id}/retry", m -> m.webhooks().retryDelivery("whe_1", "whd_1"),
        "POST", "/v1/webhooks/whe_1/deliveries/whd_1/retry", "", null));

    // Suppressions.
    c.add(new Case("GET /v1/suppressions", m -> m.suppressions().list(ListSuppressionsOptions.builder().reason("hard_bounce").build()),
        "GET", "/v1/suppressions", "reason=hard_bounce", null));
    c.add(new Case("POST /v1/suppressions", m -> m.suppressions().add(AddSuppressionsOptions.builder().emails("you@example.com").note("Asked by phone").build()),
        "POST", "/v1/suppressions", "", "{'emails':['you@example.com'],'note':'Asked by phone'}"));
    c.add(new Case("GET /v1/suppressions/{id}", m -> m.suppressions().get("you@example.com"), "GET", "/v1/suppressions/you%40example.com", "", null));
    c.add(new Case("DELETE /v1/suppressions/{id}", m -> m.suppressions().remove("sup_1"), "DELETE", "/v1/suppressions/sup_1", "", null));

    // Inbound.
    c.add(new Case("GET /v1/inbound/addresses", m -> m.inbound().addresses().list(), "GET", "/v1/inbound/addresses", "", null));
    c.add(new Case("POST /v1/inbound/addresses", m -> m.inbound().addresses().create(CreateInboundAddressOptions.builder()
        .address("support@inbound.example.com").forwardTo("you@example.com").build()),
        "POST", "/v1/inbound/addresses", "", "{'address':'support@inbound.example.com','forward_to':'you@example.com'}"));
    c.add(new Case("GET /v1/inbound/addresses/{id}", m -> m.inbound().addresses().get("ina_1"), "GET", "/v1/inbound/addresses/ina_1", "", null));
    c.add(new Case("PATCH /v1/inbound/addresses/{id}", m -> m.inbound().addresses().update("ina_1", UpdateInboundAddressOptions.builder().forwardTo(null).build()),
        "PATCH", "/v1/inbound/addresses/ina_1", "", "{'forward_to':null}"));
    c.add(new Case("DELETE /v1/inbound/addresses/{id}", m -> m.inbound().addresses().delete("ina_1"), "DELETE", "/v1/inbound/addresses/ina_1", "", null));
    c.add(new Case("GET /v1/inbound/emails", m -> m.inbound().emails().list(ListInboundEmailsOptions.builder().unread(true).build()),
        "GET", "/v1/inbound/emails", "unread=true", null));
    c.add(new Case("GET /v1/inbound/emails/{id}", m -> m.inbound().emails().get("inm_1"), "GET", "/v1/inbound/emails/inm_1", "", null));
    c.add(new Case("POST /v1/inbound/emails/{id}/read", m -> m.inbound().emails().markRead("inm_1"), "POST", "/v1/inbound/emails/inm_1/read", "", null));
    return c;
  }

  @TestCase
  void everyOperationIsCovered() {
    assertEquals(70, OPERATIONS.size(), "operations in the OpenAPI document");
    Set<String> covered = new HashSet<>();
    for (Case c : cases()) {
      covered.add(c.op);
    }
    for (String op : OPERATIONS) {
      assertTrue(covered.contains(op), "no test for " + op);
    }
  }

  @TestCase
  void everyOperationSendsTheRightRequest() throws Exception {
    for (Case c : cases()) {
      try (MockApi api = new MockApi()) {
        c.call.accept(api.client());
        assertEquals(1, api.calls.size(), c.op);
        MockApi.Call call = api.call(0);
        assertEquals(c.method, call.method, c.op);
        assertEquals(c.path, call.path, c.op);
        assertEquals(c.query, call.query, c.op);
        if (c.body == null) {
          assertEquals("", call.body, c.op + " body");
          assertNull(call.header("Content-Type"), c.op + " Content-Type without a body");
        } else {
          assertEquals(Json.parse(q(c.body)), call.json(), c.op + " body");
        }
      }
    }
  }

  @TestCase
  void managementAnswersDecode() throws Exception {
    try (MockApi api = new MockApi(
        json(201, "{'id':'dom_1','name':'example.com','purpose':'sending','status':'pending','created_at':'2026-12-08T10:00:00.000Z',"
            + "'last_checked_at':null,'verified_at':null,'mail_from_domain':'mail.example.com',"
            + "'dmarc':{'found':false,'record':null,'parent':null},'ses':{'identity_status':null,'dkim_status':'PENDING','mail_from_status':null},"
            + "'records':[{'purpose':'mail_from_mx','type':'MX','name':'mail.example.com','value':'feedback-smtp.us-east-1.amazonses.com',"
            + "'priority':10,'required':true,'status':'pending','last_checked_at':null}]}"),
        json(201, "{'id':'whe_1','url':'https://example.com/hooks','events':['email.bounced'],'enabled':true,'secret':'whsec_abc',"
            + "'created_at':'2026-12-08T10:00:00.000Z','updated_at':'2026-12-08T10:00:00.000Z'}"),
        json(200, "{'id':'whd_1','endpoint_id':'whe_1','event_type':'email.bounced','status':'failed','attempts':3,'response_status':500,"
            + "'duration_ms':null,'payload':{'id':'evt_1'},'response_body':'oops','created_at':'2026-12-08T10:00:00.000Z'}"),
        json(200, "{'from':'2026-12-01','to':'2026-12-07','tag':null,'totals':{'sent':10,'opened':{'unique':4},'rates':{'delivery':0.9,'open':null}},"
            + "'days':[{'day':'2026-12-01','sent':2}]}"),
        json(200, "{'id':'bc_1','name':'News','status':'draft','tracking':{'opens':true,'clicks':false},'stats':{'recipients':5,'opened':2},"
            + "'reply_to':[],'created_at':'2026-12-08T10:00:00.000Z','updated_at':'2026-12-08T10:00:00.000Z'}"),
        json(200, "{'id':'inm_1','from':'Sender <sender@example.org>','to':['support@inbound.example.com'],'size':1234,'read':false,"
            + "'attachments':[{'filename':'a.pdf','content_type':'application/pdf','size':99,'url':'https://mail.example.com/files/a'}],"
            + "'received_at':'2026-12-08T10:00:00.000Z','links_expire_at':'2026-12-08T11:00:00.000Z'}"))) {
      Mailxoft mailxoft = api.client();

      Domain domain = mailxoft.domains().create("example.com");
      assertEquals("pending", domain.getStatus());
      assertEquals("PENDING", domain.getSes().getDkimStatus());
      assertEquals(10, domain.getRecords().get(0).getPriority());
      assertNull(domain.getVerifiedAt(), "verified_at");

      CreatedWebhookEndpoint endpoint = mailxoft.webhooks().create(CreateWebhookOptions.builder().url("https://example.com/hooks").build());
      assertEquals("whsec_abc", endpoint.getSecret());
      assertEquals(List.of("email.bounced"), endpoint.getEvents());

      WebhookDeliveryDetail delivery = mailxoft.webhooks().delivery("whe_1", "whd_1");
      assertEquals(500, delivery.getResponseStatus());
      assertNull(delivery.getDurationMs(), "duration_ms");
      assertEquals(Map.of("id", "evt_1"), delivery.getPayload());

      AnalyticsResponse stats = mailxoft.analytics().get();
      assertEquals(10, stats.getTotals().getSent());
      assertEquals(4, stats.getTotals().getOpened().getUnique());
      assertEquals(0.9, stats.getTotals().getRates().getDelivery());
      assertNull(stats.getTotals().getRates().getOpen(), "open rate");
      assertEquals(2, stats.getDays().get(0).getSent());
      assertEquals("2026-12-01", stats.getDays().get(0).getDay());

      Broadcast broadcast = mailxoft.broadcasts().get("bc_1");
      assertTrue(broadcast.getTracking().isOpens(), "opens tracked");
      assertEquals(2, broadcast.getStats().getOpened());

      InboundEmail inbound = mailxoft.inbound().emails().get("inm_1");
      assertEquals(1234L, inbound.getSize());
      assertEquals("a.pdf", inbound.getAttachments().get(0).getFilename());
      assertEquals(Instant.parse("2026-12-08T11:00:00Z"), inbound.getLinksExpireAt());
    }
  }
}
