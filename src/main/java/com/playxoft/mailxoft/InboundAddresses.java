package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/** Inbound addresses ({@code /v1/inbound/addresses}). */
public final class InboundAddresses {
  private final Transport http;

  InboundAddresses(Transport http) {
    this.http = http;
  }

  /** The first page of inbound addresses, newest first. */
  public Page<InboundAddress> list() {
    return list(Collections.emptyMap());
  }

  /** One page of inbound addresses, newest first. */
  public Page<InboundAddress> list(ListOptions options) {
    return list(options.query);
  }

  /** Every inbound address, fetching pages as the loop goes. */
  public Iterable<InboundAddress> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every inbound address from the given page on, fetching pages as the loop goes. */
  public Iterable<InboundAddress> listAll(ListOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<InboundAddress> list(Map<String, String> query) {
    return http.send(Transport.get("/inbound/addresses", Page.of(InboundAddress::new)).query(query));
  }

  /** Adds an inbound address. */
  public InboundAddress create(CreateInboundAddressOptions options) {
    return http.send(Transport.post("/inbound/addresses", InboundAddress::new).body(options.body));
  }

  /** One inbound address. */
  public InboundAddress get(String id) {
    return http.send(Transport.get(Transport.itemPath("inbound/addresses", id, ""), InboundAddress::new));
  }

  /** Changes an inbound address. */
  public InboundAddress update(String id, UpdateInboundAddressOptions options) {
    return http.send(Transport.patch(Transport.itemPath("inbound/addresses", id, ""), InboundAddress::new).body(options.body));
  }

  /** Removes an inbound address. */
  public Deleted delete(String id) {
    return Deleted.remove(http, Transport.itemPath("inbound/addresses", id, ""), id);
  }
}
