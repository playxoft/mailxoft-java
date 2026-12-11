package com.playxoft.mailxoft;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Typed reads of one parsed JSON object. A missing key reads like {@code null}: {@code null} for
 * objects, empty for lists and maps, zero or false for numbers and booleans.
 */
final class JsonObject {
  static final JsonObject EMPTY = new JsonObject(Collections.emptyMap());

  private final Map<String, Object> map;

  private JsonObject(Map<String, Object> map) {
    this.map = map;
  }

  @SuppressWarnings("unchecked") // Json.parse only makes maps with String keys.
  static JsonObject of(Object value) {
    if (!(value instanceof Map)) {
      throw new Json.ParseException("Expected a JSON object");
    }
    return new JsonObject((Map<String, Object>) value);
  }

  Object raw(String key) {
    return map.get(key);
  }

  boolean has(String key) {
    return map.containsKey(key);
  }

  String string(String key) {
    Object value = map.get(key);
    if (value == null) {
      return null;
    }
    if (value instanceof String) {
      return (String) value;
    }
    if (value instanceof Number || value instanceof Boolean) {
      return value.toString();
    }
    throw new Json.ParseException("\"" + key + "\" is not a string");
  }

  private Number number(String key) {
    Object value = map.get(key);
    if (value == null) {
      return null;
    }
    if (!(value instanceof Number)) {
      throw new Json.ParseException("\"" + key + "\" is not a number");
    }
    return (Number) value;
  }

  int integer(String key) {
    Number value = number(key);
    return value == null ? 0 : value.intValue();
  }

  Integer integerOrNull(String key) {
    Number value = number(key);
    return value == null ? null : value.intValue();
  }

  long longValue(String key) {
    Number value = number(key);
    return value == null ? 0L : value.longValue();
  }

  Double doubleOrNull(String key) {
    Number value = number(key);
    return value == null ? null : value.doubleValue();
  }

  Boolean boolOrNull(String key) {
    Object value = map.get(key);
    if (value == null) {
      return null;
    }
    if (!(value instanceof Boolean)) {
      throw new Json.ParseException("\"" + key + "\" is not a boolean");
    }
    return (Boolean) value;
  }

  boolean bool(String key) {
    Boolean value = boolOrNull(key);
    return value != null && value;
  }

  /** An ISO 8601 date and time, e.g. 2026-12-08T10:15:30.000Z. */
  Instant instant(String key) {
    String value = string(key);
    if (value == null) {
      return null;
    }
    try {
      return OffsetDateTime.parse(value).toInstant();
    } catch (DateTimeParseException e) {
      throw new Json.ParseException("\"" + key + "\" is not a date and time");
    }
  }

  <T> T object(String key, Function<JsonObject, T> mapper) {
    Object value = map.get(key);
    return value == null ? null : mapper.apply(of(value));
  }

  <T> List<T> list(String key, Function<JsonObject, T> mapper) {
    List<T> out = new ArrayList<>();
    for (Object item : rawList(key)) {
      out.add(mapper.apply(of(item)));
    }
    return Collections.unmodifiableList(out);
  }

  List<String> strings(String key) {
    List<String> out = new ArrayList<>();
    for (Object item : rawList(key)) {
      if (!(item instanceof String)) {
        throw new Json.ParseException("\"" + key + "\" is not a list of strings");
      }
      out.add((String) item);
    }
    return Collections.unmodifiableList(out);
  }

  private List<?> rawList(String key) {
    Object value = map.get(key);
    if (value == null) {
      return Collections.emptyList();
    }
    if (!(value instanceof List)) {
      throw new Json.ParseException("\"" + key + "\" is not a list");
    }
    return (List<?>) value;
  }

  Map<String, String> stringMap(String key) {
    Map<String, Object> raw = objectMap(key);
    if (raw == null) {
      return Collections.emptyMap();
    }
    Map<String, String> out = new LinkedHashMap<>();
    for (Map.Entry<String, Object> entry : raw.entrySet()) {
      out.put(entry.getKey(), entry.getValue() == null ? null : entry.getValue().toString());
    }
    return Collections.unmodifiableMap(out);
  }

  /** A nested object as a plain map, or null. */
  @SuppressWarnings("unchecked") // Json.parse only makes maps with String keys.
  Map<String, Object> objectMap(String key) {
    Object value = map.get(key);
    if (value == null) {
      return null;
    }
    if (!(value instanceof Map)) {
      throw new Json.ParseException("\"" + key + "\" is not an object");
    }
    return Collections.unmodifiableMap((Map<String, Object>) value);
  }
}
