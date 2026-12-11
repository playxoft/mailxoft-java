package com.playxoft.mailxoft;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * A local Mailxoft API on {@code com.sun.net.httpserver.HttpServer}. It records every request and
 * answers with the given responders, in order; after the last one it answers 200 {}.
 */
final class MockApi implements AutoCloseable {
  static final String KEY = "mx_test_abc123";

  /** One request the mock got. */
  static final class Call {
    final String method;
    /** The raw (still encoded) path, e.g. /v1/contacts/you%2Bnews%40example.com. */
    final String path;
    /** The raw query, or "" when there is none. */
    final String query;
    final Map<String, List<String>> headers;
    final String body;

    Call(HttpExchange exchange, String body) {
      this.method = exchange.getRequestMethod();
      this.path = exchange.getRequestURI().getRawPath();
      this.query = exchange.getRequestURI().getRawQuery() == null ? "" : exchange.getRequestURI().getRawQuery();
      Map<String, List<String>> copy = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      copy.putAll(exchange.getRequestHeaders());
      this.headers = copy;
      this.body = body;
    }

    String header(String name) {
      List<String> values = headers.get(name);
      return values == null || values.isEmpty() ? null : values.get(0);
    }

    /** The body parsed as JSON. */
    Object json() {
      return Json.parse(body);
    }
  }

  /** Answers one request. */
  interface Responder {
    void respond(HttpExchange exchange) throws IOException;
  }

  private final HttpServer server;
  private final ExecutorService executor = Executors.newCachedThreadPool();
  private final List<Responder> responders;
  final List<Call> calls = Collections.synchronizedList(new ArrayList<>());
  final List<Long> sleeps = Collections.synchronizedList(new ArrayList<>());

  MockApi(Responder... responders) throws IOException {
    this.responders = Arrays.asList(responders);
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", this::handle);
    // Handlers run on their own threads, so a hanging one does not block the next request.
    server.setExecutor(executor);
    server.start();
  }

  String url() {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  private void handle(HttpExchange exchange) throws IOException {
    String body;
    try (InputStream in = exchange.getRequestBody()) {
      body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    int index;
    synchronized (calls) {
      calls.add(new Call(exchange, body));
      index = calls.size() - 1;
    }
    Responder responder = index < responders.size() ? responders.get(index) : json(200, "{}");
    responder.respond(exchange);
  }

  Call call(int index) {
    return calls.get(index);
  }

  /** A client for this mock that records its waits instead of sleeping. */
  Mailxoft client() {
    return client(builder -> {});
  }

  Mailxoft client(Consumer<Mailxoft.Builder> settings) {
    Mailxoft.Builder builder = Mailxoft.builder().apiKey(KEY).baseUrl(url()).env(name -> null);
    settings.accept(builder);
    Mailxoft mailxoft = builder.build();
    mailxoft.transport.sleeper = sleeps::add;
    mailxoft.transport.random = () -> 0;
    return mailxoft;
  }

  @Override
  public void close() {
    server.stop(0);
    executor.shutdownNow();
  }

  /** Test JSON is written with single quotes; this turns them into double quotes. */
  static String q(String json) {
    return json.replace('\'', '"');
  }

  /** Answers with a JSON body and optional header pairs ("Name", "value", ...). */
  static Responder json(int status, String body, String... headers) {
    return exchange -> {
      for (int i = 0; i + 1 < headers.length; i += 2) {
        exchange.getResponseHeaders().set(headers[i], headers[i + 1]);
      }
      exchange.getResponseHeaders().set("Content-Type", "application/json");
      send(exchange, status, q(body));
    };
  }

  /** Answers with the API's error shape. */
  static Responder error(int status, String code, String... headers) {
    return json(status, "{'error':{'code':'" + code + "','message':'Error " + code + "','docs':'/docs/errors#" + code + "'}}", headers);
  }

  /** Answers with a body that is not JSON. */
  static Responder raw(int status, String body) {
    return exchange -> send(exchange, status, body);
  }

  /** Answers with a redirect to location. */
  static Responder redirect(int status, String location) {
    return exchange -> {
      exchange.getResponseHeaders().set("Location", location);
      send(exchange, status, "");
    };
  }

  /** Closes the connection without an answer, like a network failure. */
  static Responder drop() {
    return HttpExchange::close;
  }

  /** Waits before answering, longer than a short client timeout. */
  static Responder hang(long millis) {
    return exchange -> {
      try {
        Thread.sleep(millis);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      exchange.close();
    };
  }

  /** The server's answer to a repeat of a keyed request that has not finished. */
  static Responder stillRunning() {
    return json(409, "{'error':{'code':'idempotency_conflict','message':'Still running.','details':{'reason':'in_progress'}}}");
  }

  private static void send(HttpExchange exchange, int status, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    // A fresh connection per request, so a dropped one is never reused.
    exchange.getResponseHeaders().set("Connection", "close");
    exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
    if (bytes.length > 0) {
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(bytes);
      }
    }
    exchange.close();
  }
}
