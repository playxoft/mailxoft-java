package com.playxoft.mailxoft;

import java.util.Objects;

/** Assertions for the tests. */
final class Assert {
  private Assert() {}

  /** Code that may throw. */
  interface Block {
    void run() throws Exception;
  }

  static void assertEquals(Object expected, Object actual) {
    assertEquals(expected, actual, "");
  }

  static void assertEquals(Object expected, Object actual, String message) {
    if (!Objects.equals(expected, actual)) {
      throw new AssertionError(prefix(message) + "expected <" + expected + "> but was <" + actual + ">");
    }
  }

  static void assertTrue(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }

  static void assertFalse(boolean condition, String message) {
    assertTrue(!condition, message);
  }

  static void assertNull(Object value, String message) {
    if (value != null) {
      throw new AssertionError(prefix(message) + "expected null but was <" + value + ">");
    }
  }

  static void assertContains(String text, String part) {
    if (text == null || !text.contains(part)) {
      throw new AssertionError("expected <" + text + "> to contain <" + part + ">");
    }
  }

  static <T extends Throwable> T assertThrows(Class<T> type, Block block) {
    try {
      block.run();
    } catch (Throwable e) {
      if (type.isInstance(e)) {
        return type.cast(e);
      }
      throw new AssertionError("expected " + type.getSimpleName() + " but got " + e, e);
    }
    throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
  }

  private static String prefix(String message) {
    return message == null || message.isEmpty() ? "" : message + ": ";
  }
}
