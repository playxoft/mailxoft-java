package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Contacts ({@code /v1/contacts}). Contacts can be found by ID or email. Needs a full access key. */
public final class Contacts {
  private final Transport http;

  Contacts(Transport http) {
    this.http = http;
  }

  /** The first page of contacts, newest first. */
  public Page<Contact> list() {
    return list(Collections.emptyMap());
  }

  /** One page of contacts that match the filters, newest first. */
  public Page<Contact> list(ListContactsOptions options) {
    return list(options.query);
  }

  /** Every contact, fetching pages as the loop goes. */
  public Iterable<Contact> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every contact that matches the filters, fetching pages as the loop goes. */
  public Iterable<Contact> listAll(ListContactsOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<Contact> list(Map<String, String> query) {
    return http.send(Transport.get("/contacts", Page.of(Contact::new)).query(query));
  }

  /**
   * Creates the contact, or updates the one with the same email (names sent are filled in, fields
   * are merged). The same call twice gives the same contact, so it is safe to retry.
   */
  public ContactDetail create(CreateContactOptions options) {
    return http.send(Transport.post("/contacts", ContactDetail::new).body(options.body).safeToRetry());
  }

  /** Like {@link #create} for up to 500 contacts. */
  public BulkContactsResponse bulk(BulkContactsOptions options) {
    return http.send(Transport.post("/contacts/bulk", BulkContactsResponse::new).body(options.body));
  }

  /** One contact, by ID ({@code con_...}) or email. */
  public ContactDetail get(String idOrEmail) {
    return http.send(Transport.get(Transport.itemPath("contacts", idOrEmail, ""), ContactDetail::new));
  }

  /** Changes a contact, by ID or email. */
  public ContactDetail update(String idOrEmail, UpdateContactOptions options) {
    return http.send(Transport.patch(Transport.itemPath("contacts", idOrEmail, ""), ContactDetail::new).body(options.body));
  }

  /** Removes a contact, by ID or email. */
  public Deleted delete(String idOrEmail) {
    return Deleted.remove(http, Transport.itemPath("contacts", idOrEmail, ""), idOrEmail);
  }

  /** Unsubscribes a contact from every email of the workspace. Safe to retry. */
  public ContactDetail unsubscribe(String idOrEmail) {
    return subscription(idOrEmail, "/unsubscribe", null);
  }

  /** Unsubscribes a contact from one audience. Safe to retry. */
  public ContactDetail unsubscribe(String idOrEmail, String audienceId) {
    return subscription(idOrEmail, "/unsubscribe", audienceId);
  }

  /** Undoes an unsubscribe from the workspace. Only when the person asked for it. Safe to retry. */
  public ContactDetail resubscribe(String idOrEmail) {
    return subscription(idOrEmail, "/resubscribe", null);
  }

  /** Undoes an unsubscribe from one audience. Only when the person asked for it. Safe to retry. */
  public ContactDetail resubscribe(String idOrEmail, String audienceId) {
    return subscription(idOrEmail, "/resubscribe", audienceId);
  }

  private ContactDetail subscription(String idOrEmail, String action, String audienceId) {
    Map<String, Object> body = new LinkedHashMap<>();
    Fields.put(body, "audience_id", audienceId);
    return http.send(Transport.post(Transport.itemPath("contacts", idOrEmail, action), ContactDetail::new)
        .body(body)
        .safeToRetry());
  }
}
