package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/** Sending domains ({@code /v1/domains}). Needs a full access key. */
public final class Domains {
  private final Transport http;

  Domains(Transport http) {
    this.http = http;
  }

  /** The first page of domains, newest first. */
  public Page<DomainSummary> list() {
    return list(Collections.emptyMap());
  }

  /** One page of domains, newest first. */
  public Page<DomainSummary> list(ListOptions options) {
    return list(options.query);
  }

  /** Every domain, fetching pages as the loop goes. */
  public Iterable<DomainSummary> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every domain from the given page on, fetching pages as the loop goes. */
  public Iterable<DomainSummary> listAll(ListOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<DomainSummary> list(Map<String, String> query) {
    return http.send(Transport.get("/domains", Page.of(DomainSummary::new)).query(query));
  }

  /** Adds a domain and answers with the DNS records to add. */
  public Domain create(CreateDomainOptions options) {
    return http.send(Transport.post("/domains", Domain::new).body(options.body));
  }

  /** Adds a sending domain, e.g. {@code example.com}. */
  public Domain create(String name) {
    return create(CreateDomainOptions.builder().name(name).build());
  }

  /** One domain with its DNS records. */
  public Domain get(String id) {
    return http.send(Transport.get(Transport.itemPath("domains", id, ""), Domain::new));
  }

  /** Checks the domain now (Amazon SES and DNS). Safe to retry. */
  public Domain verify(String id) {
    return http.send(Transport.post(Transport.itemPath("domains", id, "/verify"), Domain::new).safeToRetry());
  }

  /** Adds the DNS records to the domain's Cloudflare zone, when the instance manages it. */
  public AutoDnsResult autoDns(String id) {
    return http.send(Transport.post(Transport.itemPath("domains", id, "/auto-dns"), AutoDnsResult::new));
  }

  /** Removes a domain. */
  public DeleteDomainResponse delete(String id) {
    return http.send(Transport.delete(Transport.itemPath("domains", id, ""), DeleteDomainResponse::new)
        .afterLostAnswer(err -> ErrorCode.NOT_FOUND.equals(err.getCode())
            ? new DeleteDomainResponse(JsonObject.of(Map.of("id", id, "deleted", true)))
            : null));
  }
}
