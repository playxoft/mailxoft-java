package com.playxoft.mailxoft;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * A tiny test harness, so the tests run with plain {@code javac} and {@code java} (see
 * scripts/test.sh). Maven runs the same tests through JUnit (JUnitBridgeTest).
 */
public final class TestRunner {
  static final List<Class<?>> TEST_CLASSES = Arrays.asList(
      JsonTest.class,
      ConfigTest.class,
      ClientTest.class,
      ErrorTest.class,
      RetryTest.class,
      OperationsTest.class,
      PaginationTest.class,
      WebhookTest.class);

  /** One test: a method marked with {@link TestCase}. */
  static final class NamedTest {
    final String name;
    private final Method method;

    NamedTest(Method method) {
      this.name = method.getDeclaringClass().getSimpleName() + "." + method.getName();
      this.method = method;
    }

    /** Runs the test on a new instance of its class. */
    void run() throws Throwable {
      try {
        Object instance = method.getDeclaringClass().getDeclaredConstructor().newInstance();
        method.setAccessible(true);
        method.invoke(instance);
      } catch (InvocationTargetException e) {
        throw e.getCause();
      }
    }
  }

  static List<NamedTest> allTests() {
    List<NamedTest> tests = new ArrayList<>();
    for (Class<?> type : TEST_CLASSES) {
      Method[] methods = type.getDeclaredMethods();
      Arrays.sort(methods, Comparator.comparing(Method::getName));
      for (Method method : methods) {
        if (method.isAnnotationPresent(TestCase.class)) {
          tests.add(new NamedTest(method));
        }
      }
    }
    return tests;
  }

  public static void main(String[] args) {
    List<NamedTest> tests = allTests();
    List<String> failures = new ArrayList<>();
    long started = System.nanoTime();
    for (NamedTest test : tests) {
      try {
        test.run();
        System.out.println("PASS " + test.name);
      } catch (Throwable e) {
        failures.add(test.name);
        System.out.println("FAIL " + test.name + ": " + e);
        e.printStackTrace(System.out);
      }
    }
    long millis = (System.nanoTime() - started) / 1_000_000;
    System.out.println();
    System.out.println((tests.size() - failures.size()) + " passed, " + failures.size() + " failed, "
        + tests.size() + " tests in " + millis + " ms");
    for (String failure : failures) {
      System.out.println("  failed: " + failure);
    }
    System.exit(failures.isEmpty() ? 0 : 1);
  }
}
