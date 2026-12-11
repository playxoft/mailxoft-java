#!/usr/bin/env bash
# Runs the tests with plain javac and java: no Maven, no JUnit, no downloads.
# Usage: scripts/test.sh
set -euo pipefail

cd "$(dirname "$0")/.."

out="target/script-test"
rm -rf "$out"
mkdir -p "$out/classes" "$out/test-classes"

# The library, built for Java 11 with every lint warning treated as an error.
javac --release 11 -Xlint:all -Werror -encoding UTF-8 -d "$out/classes" \
  $(find src/main/java -name '*.java')

# The tests, without the JUnit bridge (Maven runs that one).
javac --release 11 -encoding UTF-8 -cp "$out/classes" -d "$out/test-classes" \
  $(find src/test/java -name '*.java' ! -name 'JUnitBridgeTest.java')

# A known test key in the environment, so the test of `new Mailxoft()` can check it is read.
MAILXOFT_API_KEY=mx_test_from_env MAILXOFT_API_URL= \
  java -cp "$out/classes:$out/test-classes" com.playxoft.mailxoft.TestRunner
