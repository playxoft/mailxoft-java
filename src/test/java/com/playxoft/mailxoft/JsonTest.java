package com.playxoft.mailxoft;

import static com.playxoft.mailxoft.Assert.assertEquals;
import static com.playxoft.mailxoft.Assert.assertThrows;
import static com.playxoft.mailxoft.Assert.assertTrue;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class JsonTest {
  @TestCase
  void readsEveryKindOfValue() {
    Object value = Json.parse(" {\"a\": [1, -2.5, 3e2, true, false, null], \"b\": {\"c\": \"d\"}, \"big\": 12345678901234567890} ");
    Map<?, ?> map = (Map<?, ?>) value;
    assertEquals(Arrays.asList(1L, -2.5, 300.0, true, false, null), map.get("a"));
    assertEquals("d", ((Map<?, ?>) map.get("b")).get("c"));
    assertEquals(1.2345678901234567E19, map.get("big"));
  }

  @TestCase
  void readsEscapesAndUnicode() {
    Object value = Json.parse("\"q\\\" b\\\\ s\\/ n\\n t\\t u\\u00e9 \\ud83d\\ude00 raw \u00e9\"");
    assertEquals("q\" b\\ s/ n\n t\t u\u00e9 \ud83d\ude00 raw \u00e9", value);
  }

  @TestCase
  void writesValuesAndKeepsHtmlAsWritten() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("html", "<p>Hi & \"bye\"</p>\n");
    body.put("n", 3);
    body.put("x", 1.5);
    body.put("ok", true);
    body.put("none", null);
    body.put("list", List.of("a", 2L));
    body.put("at", Instant.parse("2026-12-24T09:00:00Z"));
    body.put("control", "\u0001");
    assertEquals("{\"html\":\"<p>Hi & \\\"bye\\\"</p>\\n\",\"n\":3,\"x\":1.5,\"ok\":true,\"none\":null,"
        + "\"list\":[\"a\",2],\"at\":\"2026-12-24T09:00:00Z\",\"control\":\"\\u0001\"}", Json.write(body));
  }

  @TestCase
  void roundTrips() {
    String text = "{\"a\":[1,2.5,\"x\",{\"b\":null}],\"c\":\"\u00e9\\n\"}";
    assertEquals(text, Json.write(Json.parse(text)));
  }

  @TestCase
  void refusesBrokenJson() {
    for (String broken : new String[] {"", "{", "{\"a\":}", "[1,]", "tru", "\"open", "{} extra", "01", "{'a':1}", "1.", "-"}) {
      assertThrows(Json.ParseException.class, () -> Json.parse(broken));
    }
  }

  @TestCase
  void limitsNestingTo64Levels() {
    assertEquals(List.of(), unwrap(Json.parse("[".repeat(64) + "]".repeat(64)), 63));
    assertThrows(Json.ParseException.class, () -> Json.parse("[".repeat(65) + "]".repeat(65)));
    assertThrows(Json.ParseException.class, () -> Json.parse("{\"a\":".repeat(65) + "1" + "}".repeat(65)));
  }

  private static Object unwrap(Object value, int levels) {
    for (int i = 0; i < levels; i++) {
      value = ((List<?>) value).get(0);
    }
    return value;
  }

  @TestCase
  void refusesValuesThatAreNotJson() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Json.write(new Object()));
    assertTrue(e.getMessage().contains("cannot send a java.lang.Object as JSON"), e.getMessage());
    assertThrows(IllegalArgumentException.class, () -> Json.write(Double.NaN));
  }

  @TestCase
  void readsTypedFields() {
    JsonObject json = JsonObject.of(Json.parse(MockApi.q(
        "{'s':'x','n':5,'d':0.25,'b':true,'t':'2026-12-08T10:15:30.000Z','list':['a'],'map':{'k':'v'},'nil':null}")));
    assertEquals("x", json.string("s"));
    assertEquals(5, json.integer("n"));
    assertEquals(0.25, json.doubleOrNull("d"));
    assertTrue(json.bool("b"), "bool");
    assertEquals(Instant.parse("2026-12-08T10:15:30Z"), json.instant("t"));
    assertEquals(List.of("a"), json.strings("list"));
    assertEquals(Map.of("k", "v"), json.stringMap("map"));
    assertEquals(null, json.string("nil"));
    assertEquals(0, json.integer("missing"));
    assertEquals(List.of(), json.strings("missing"));
    assertThrows(Json.ParseException.class, () -> json.integer("s"));
    assertThrows(Json.ParseException.class, () -> json.instant("s"));
  }
}
