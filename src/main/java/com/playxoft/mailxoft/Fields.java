package com.playxoft.mailxoft;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Helpers the option builders share. */
final class Fields {
  private Fields() {}

  /** Sets a field, or leaves it out when value is null. */
  static void put(Map<String, Object> body, String key, Object value) {
    if (value == null) {
      body.remove(key);
    } else {
      body.put(key, value);
    }
  }

  /** Sets a field the API lets you clear: null is sent as JSON null. */
  static void putNullable(Map<String, Object> body, String key, Object value) {
    body.put(key, value);
  }

  /** Adds one entry to a map field. */
  @SuppressWarnings("unchecked") // Only this class puts maps in these fields.
  static void putEntry(Map<String, Object> body, String key, String name, Object value) {
    Object current = body.get(key);
    Map<String, Object> map = current instanceof Map ? new LinkedHashMap<>((Map<String, Object>) current) : new LinkedHashMap<>();
    map.put(name, value);
    body.put(key, map);
  }

  static Map<String, Object> copy(Map<String, Object> body) {
    return Collections.unmodifiableMap(new LinkedHashMap<>(body));
  }

  static List<String> list(String... values) {
    return values == null ? null : List.copyOf(Arrays.asList(values));
  }

  static <T> List<T> list(List<T> values) {
    return values == null ? null : List.copyOf(values);
  }

  /** ISO 8601 with the offset and seconds, e.g. 2026-12-10T09:00:00+05:30. */
  static String time(OffsetDateTime time) {
    return time == null ? null : DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(time);
  }

  /** ISO 8601 in UTC, e.g. 2026-12-10T03:30:00Z. */
  static String time(Instant time) {
    return time == null ? null : time.toString();
  }

  /** Encodes one URL path segment or query value, like JavaScript's encodeURIComponent. */
  static String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
  }

  static String requireId(String id, String name) {
    if (id == null || id.isEmpty()) {
      throw new IllegalArgumentException("Mailxoft: " + name + " is required.");
    }
    return id;
  }
}
