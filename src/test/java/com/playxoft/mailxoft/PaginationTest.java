package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.MockApi.error;
import static com.playxoft.mailxoft.MockApi.json;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

class PaginationTest {
  static MockApi.Responder page(String next, String... ids) {
    StringBuilder data = new StringBuilder();
    for (String id : ids) {
      data.append(data.length() == 0 ? "" : ",").append("{'id':'").append(id).append("','email':'").append(id).append("@example.com'}");
    }
    return json(200, "{'data':[" + data + "],'next_cursor':" + (next == null ? "null" : "'" + next + "'") + "}");
  }

  @TestCase
  void walksEveryPagePassingTheCursorAndFilters() throws Exception {
    try (MockApi api = new MockApi(page("con_2", "con_3", "con_2"), page(null, "con_1"))) {
      List<String> ids = new ArrayList<>();
      for (Contact contact : api.client().contacts().listAll(ListContactsOptions.builder().limit(2).audienceId("aud_1").status("subscribed").build())) {
        ids.add(contact.getId());
      }
      assertEquals(List.of("con_3", "con_2", "con_1"), ids);
      assertEquals(2, api.calls.size());
      assertEquals("limit=2&audience_id=aud_1&status=subscribed", api.call(0).query);
      assertEquals("limit=2&audience_id=aud_1&status=subscribed&cursor=con_2", api.call(1).query);
    }
  }

  @TestCase
  void stopsFetchingWhenTheLoopStops() throws Exception {
    try (MockApi api = new MockApi(page("dom_1", "dom_2", "dom_1"), page(null, "dom_0"))) {
      Iterator<DomainSummary> it = api.client().domains().listAll().iterator();
      assertEquals("dom_2", it.next().getId());
      assertEquals(1, api.calls.size(), "fetched a page too many");
    }
  }

  @TestCase
  void handlesAnEmptyListAndErrors() throws Exception {
    try (MockApi api = new MockApi(page(null))) {
      assertEquals(false, api.client().templates().listAll().iterator().hasNext());
    }
    try (MockApi api = new MockApi(page("sup_1", "sup_1"), error(403, "restricted_api_key"))) {
      Iterator<Suppression> it = api.client().suppressions().listAll().iterator();
      assertEquals("sup_1", it.next().getId());
      MailxoftException e = assertThrows(MailxoftException.class, it::hasNext);
      assertEquals(ErrorCode.RESTRICTED_API_KEY, e.getCode());
    }
  }

  @TestCase
  void startsAtTheGivenCursorAndCoversEveryList() throws Exception {
    try (MockApi api = new MockApi()) {
      Mailxoft mailxoft = api.client();
      mailxoft.emails().listAll(ListEmailsOptions.builder().cursor("em_9").build()).iterator().hasNext();
      mailxoft.audiences().listAll().iterator().hasNext();
      mailxoft.broadcasts().listAll().iterator().hasNext();
      mailxoft.webhooks().listAll().iterator().hasNext();
      mailxoft.inbound().addresses().listAll().iterator().hasNext();
      mailxoft.inbound().emails().listAll(ListInboundEmailsOptions.builder().q("invoice").build()).iterator().hasNext();
      assertEquals(6, api.calls.size());
      assertEquals("cursor=em_9", api.call(0).query);
      assertEquals("q=invoice", api.call(5).query);
    }
  }
}
