package com.playxoft.mailxoft;

import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A small JSON reader and writer, so the SDK needs no dependencies.
 *
 * <p>Reading gives {@code Map<String, Object>} (in key order), {@code List<Object>}, {@code String},
 * {@code Long} (whole numbers), {@code Double}, {@code Boolean} and {@code null}.
 */
final class Json {
  /** How deep objects and lists may nest. Mailxoft answers nest a few levels. */
  private static final int MAX_DEPTH = 64;

  private Json() {}

  /** The text is not valid JSON, or not the shape the SDK expected. */
  static final class ParseException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    ParseException(String message) {
      super(message);
    }
  }

  static Object parse(String text) {
    Parser parser = new Parser(text);
    parser.skipSpace();
    Object value = parser.value(0);
    parser.skipSpace();
    if (parser.pos != text.length()) {
      throw parser.error("Unexpected text after the value");
    }
    return value;
  }

  static String write(Object value) {
    StringBuilder out = new StringBuilder();
    write(out, value);
    return out.toString();
  }

  private static void write(StringBuilder out, Object value) {
    if (value == null) {
      out.append("null");
    } else if (value instanceof CharSequence || value instanceof Character || value instanceof UUID) {
      writeString(out, value.toString());
    } else if (value instanceof Boolean) {
      out.append(value);
    } else if (value instanceof Double || value instanceof Float) {
      double number = ((Number) value).doubleValue();
      if (Double.isNaN(number) || Double.isInfinite(number)) {
        throw new IllegalArgumentException("JSON cannot hold " + number);
      }
      out.append(value);
    } else if (value instanceof Number) {
      out.append(value);
    } else if (value instanceof Map) {
      out.append('{');
      boolean first = true;
      for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
        if (!first) {
          out.append(',');
        }
        first = false;
        writeString(out, String.valueOf(entry.getKey()));
        out.append(':');
        write(out, entry.getValue());
      }
      out.append('}');
    } else if (value instanceof Iterable) {
      out.append('[');
      boolean first = true;
      for (Object item : (Iterable<?>) value) {
        if (!first) {
          out.append(',');
        }
        first = false;
        write(out, item);
      }
      out.append(']');
    } else if (value instanceof Object[]) {
      write(out, java.util.Arrays.asList((Object[]) value));
    } else if (value instanceof TemporalAccessor) {
      writeString(out, value.toString());
    } else if (value instanceof Enum) {
      writeString(out, ((Enum<?>) value).name());
    } else {
      throw new IllegalArgumentException(
          "Mailxoft: cannot send a " + value.getClass().getName() + " as JSON. Use a String, number, boolean, Map or List.");
    }
  }

  private static void writeString(StringBuilder out, String text) {
    out.append('"');
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      switch (c) {
        case '"':
          out.append("\\\"");
          break;
        case '\\':
          out.append("\\\\");
          break;
        case '\n':
          out.append("\\n");
          break;
        case '\r':
          out.append("\\r");
          break;
        case '\t':
          out.append("\\t");
          break;
        case '\b':
          out.append("\\b");
          break;
        case '\f':
          out.append("\\f");
          break;
        default:
          if (c < 0x20) {
            out.append(String.format("\\u%04x", (int) c));
          } else {
            out.append(c);
          }
      }
    }
    out.append('"');
  }

  private static final class Parser {
    private final String text;
    private int pos;

    Parser(String text) {
      this.text = text;
    }

    ParseException error(String message) {
      return new ParseException(message + " at position " + pos);
    }

    void skipSpace() {
      while (pos < text.length()) {
        char c = text.charAt(pos);
        if (c != ' ' && c != '\n' && c != '\r' && c != '\t') {
          return;
        }
        pos++;
      }
    }

    private boolean at(char c) {
      return pos < text.length() && text.charAt(pos) == c;
    }

    private void expect(char c) {
      if (!at(c)) {
        throw error("Expected '" + c + "'");
      }
      pos++;
    }

    Object value(int depth) {
      if (depth >= MAX_DEPTH) {
        throw error("Too deeply nested");
      }
      if (pos >= text.length()) {
        throw error("Unexpected end");
      }
      char c = text.charAt(pos);
      switch (c) {
        case '{':
          return object(depth);
        case '[':
          return array(depth);
        case '"':
          return string();
        case 't':
          literal("true");
          return Boolean.TRUE;
        case 'f':
          literal("false");
          return Boolean.FALSE;
        case 'n':
          literal("null");
          return null;
        default:
          if (c == '-' || (c >= '0' && c <= '9')) {
            return number();
          }
          throw error("Unexpected character");
      }
    }

    private void literal(String word) {
      if (!text.startsWith(word, pos)) {
        throw error("Unexpected character");
      }
      pos += word.length();
    }

    private Map<String, Object> object(int depth) {
      pos++;
      Map<String, Object> map = new LinkedHashMap<>();
      skipSpace();
      if (at('}')) {
        pos++;
        return map;
      }
      while (true) {
        skipSpace();
        if (!at('"')) {
          throw error("Expected a name in quotes");
        }
        String key = string();
        skipSpace();
        expect(':');
        skipSpace();
        map.put(key, value(depth + 1));
        skipSpace();
        if (at(',')) {
          pos++;
        } else if (at('}')) {
          pos++;
          return map;
        } else {
          throw error("Expected ',' or '}'");
        }
      }
    }

    private List<Object> array(int depth) {
      pos++;
      List<Object> list = new ArrayList<>();
      skipSpace();
      if (at(']')) {
        pos++;
        return list;
      }
      while (true) {
        skipSpace();
        list.add(value(depth + 1));
        skipSpace();
        if (at(',')) {
          pos++;
        } else if (at(']')) {
          pos++;
          return list;
        } else {
          throw error("Expected ',' or ']'");
        }
      }
    }

    private String string() {
      pos++;
      StringBuilder out = new StringBuilder();
      while (true) {
        if (pos >= text.length()) {
          throw error("Unterminated string");
        }
        char c = text.charAt(pos++);
        if (c == '"') {
          return out.toString();
        }
        if (c < 0x20) {
          throw error("Control character in a string");
        }
        if (c != '\\') {
          out.append(c);
          continue;
        }
        if (pos >= text.length()) {
          throw error("Unterminated string");
        }
        char escaped = text.charAt(pos++);
        switch (escaped) {
          case '"':
          case '\\':
          case '/':
            out.append(escaped);
            break;
          case 'b':
            out.append('\b');
            break;
          case 'f':
            out.append('\f');
            break;
          case 'n':
            out.append('\n');
            break;
          case 'r':
            out.append('\r');
            break;
          case 't':
            out.append('\t');
            break;
          case 'u':
            if (pos + 4 > text.length()) {
              throw error("Bad \\u escape");
            }
            try {
              out.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
            } catch (NumberFormatException e) {
              throw error("Bad \\u escape");
            }
            pos += 4;
            break;
          default:
            throw error("Bad escape");
        }
      }
    }

    private Number number() {
      int start = pos;
      if (at('-')) {
        pos++;
      }
      if (at('0')) {
        pos++;
      } else {
        digits();
      }
      boolean whole = true;
      if (at('.')) {
        whole = false;
        pos++;
        digits();
      }
      if (at('e') || at('E')) {
        whole = false;
        pos++;
        if (at('+') || at('-')) {
          pos++;
        }
        digits();
      }
      String number = text.substring(start, pos);
      if (whole) {
        try {
          return Long.parseLong(number);
        } catch (NumberFormatException tooBig) {
          // Falls through to a double.
        }
      }
      return Double.parseDouble(number);
    }

    private void digits() {
      int start = pos;
      while (pos < text.length() && text.charAt(pos) >= '0' && text.charAt(pos) <= '9') {
        pos++;
      }
      if (pos == start) {
        throw error("Expected a digit");
      }
    }
  }
}
