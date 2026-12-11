package com.playxoft.mailxoft;

import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Runs the {@link TestRunner} tests under JUnit, so {@code mvn test} reports each one. Without
 * JUnit, scripts/test.sh runs the same tests and skips this file.
 */
class JUnitBridgeTest {
  @TestFactory
  Stream<DynamicTest> mailxoftTests() {
    return TestRunner.allTests().stream().map(test -> DynamicTest.dynamicTest(test.name, test::run));
  }
}
