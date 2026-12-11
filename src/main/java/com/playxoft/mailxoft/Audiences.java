package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/**
 * Audiences ({@code /v1/audiences}). List an audience's contacts with
 * {@code contacts().list(ListContactsOptions.builder().audienceId(id).build())}. Needs a full access key.
 */
public final class Audiences {
  private final Transport http;

  Audiences(Transport http) {
    this.http = http;
  }

  /** The first page of audiences, newest first. */
  public Page<Audience> list() {
    return list(Collections.emptyMap());
  }

  /** One page of audiences, newest first. */
  public Page<Audience> list(ListOptions options) {
    return list(options.query);
  }

  /** Every audience, fetching pages as the loop goes. */
  public Iterable<Audience> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every audience from the given page on, fetching pages as the loop goes. */
  public Iterable<Audience> listAll(ListOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<Audience> list(Map<String, String> query) {
    return http.send(Transport.get("/audiences", Page.of(Audience::new)).query(query));
  }

  /** Adds an audience. */
  public Audience create(CreateAudienceOptions options) {
    return http.send(Transport.post("/audiences", Audience::new).body(options.body));
  }

  /** Adds an audience with just a name. */
  public Audience create(String name) {
    return create(CreateAudienceOptions.builder().name(name).build());
  }

  /** One audience. */
  public Audience get(String id) {
    return http.send(Transport.get(Transport.itemPath("audiences", id, ""), Audience::new));
  }

  /** Changes an audience's name or description. */
  public Audience update(String id, UpdateAudienceOptions options) {
    return http.send(Transport.patch(Transport.itemPath("audiences", id, ""), Audience::new).body(options.body));
  }

  /** Removes an audience. The contacts stay. */
  public Deleted delete(String id) {
    return Deleted.remove(http, Transport.itemPath("audiences", id, ""), id);
  }

  /** Adds contacts to an audience. Adding a contact twice changes nothing, so this is safe to retry. */
  public AddAudienceContactsResponse addContacts(String id, AddAudienceContactsOptions options) {
    return http.send(Transport.post(Transport.itemPath("audiences", id, "/contacts"), AddAudienceContactsResponse::new)
        .body(options.body)
        .safeToRetry());
  }

  /** Removes a contact from an audience, by contact ID or email. The contact itself stays. */
  public RemoveAudienceContactResponse removeContact(String id, String contactIdOrEmail) {
    String contact = Fields.encode(Fields.requireId(contactIdOrEmail, "The contact ID or email"));
    return http.send(Transport.delete(Transport.itemPath("audiences", id, "/contacts/" + contact),
        RemoveAudienceContactResponse::new));
  }
}
