package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/** Addresses the workspace never sends to ({@code /v1/suppressions}). Needs a full access key. */
public final class Suppressions {
  private final Transport http;

  Suppressions(Transport http) {
    this.http = http;
  }

  /** The first page of suppressions, newest first. */
  public Page<Suppression> list() {
    return list(Collections.emptyMap());
  }

  /** One page of suppressions that match the filters, newest first. */
  public Page<Suppression> list(ListSuppressionsOptions options) {
    return list(options.query);
  }

  /** Every suppression, fetching pages as the loop goes. */
  public Iterable<Suppression> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every suppression that matches the filters, fetching pages as the loop goes. */
  public Iterable<Suppression> listAll(ListSuppressionsOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<Suppression> list(Map<String, String> query) {
    return http.send(Transport.get("/suppressions", Page.of(Suppression::new)).query(query));
  }

  /** Suppresses up to 500 addresses, reason {@code manual}. Adding one twice changes nothing, so it is safe to retry. */
  public AddSuppressionsResponse add(AddSuppressionsOptions options) {
    return http.send(Transport.post("/suppressions", AddSuppressionsResponse::new).body(options.body).safeToRetry());
  }

  /** One suppression, by ID or email. {@code not_found} means the address is not suppressed. */
  public Suppression get(String idOrEmail) {
    return http.send(Transport.get(Transport.itemPath("suppressions", idOrEmail, ""), Suppression::new));
  }

  /** Takes an address off the list, by ID or email: emails can go to it again. */
  public Deleted remove(String idOrEmail) {
    return Deleted.remove(http, Transport.itemPath("suppressions", idOrEmail, ""), idOrEmail);
  }
}
