package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/** Received emails ({@code /v1/inbound/emails}). */
public final class InboundEmails {
  private final Transport http;

  InboundEmails(Transport http) {
    this.http = http;
  }

  /** The first page of received emails, newest first. */
  public Page<InboundEmailSummary> list() {
    return list(Collections.emptyMap());
  }

  /** One page of received emails that match the filters, newest first. */
  public Page<InboundEmailSummary> list(ListInboundEmailsOptions options) {
    return list(options.query);
  }

  /** Every received email, fetching pages as the loop goes. */
  public Iterable<InboundEmailSummary> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every received email that matches the filters, fetching pages as the loop goes. */
  public Iterable<InboundEmailSummary> listAll(ListInboundEmailsOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<InboundEmailSummary> list(Map<String, String> query) {
    return http.send(Transport.get("/inbound/emails", Page.of(InboundEmailSummary::new)).query(query));
  }

  /** One received email with signed download links (valid for one hour). It does not mark it read. */
  public InboundEmail get(String id) {
    return http.send(Transport.get(Transport.itemPath("inbound/emails", id, ""), InboundEmail::new));
  }

  /** Marks a received email read. Safe to retry. */
  public MarkedInboundEmailRead markRead(String id) {
    return http.send(Transport.post(Transport.itemPath("inbound/emails", id, "/read"), MarkedInboundEmailRead::new).safeToRetry());
  }
}
