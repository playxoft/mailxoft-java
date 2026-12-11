package com.playxoft.mailxoft;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Broadcasts ({@code /v1/broadcasts}). Needs a full access key. */
public final class Broadcasts {
  private final Transport http;

  Broadcasts(Transport http) {
    this.http = http;
  }

  /** The first page of broadcasts, newest first. */
  public Page<BroadcastSummary> list() {
    return list(Collections.emptyMap());
  }

  /** One page of broadcasts, newest first. */
  public Page<BroadcastSummary> list(ListOptions options) {
    return list(options.query);
  }

  /** Every broadcast, fetching pages as the loop goes. */
  public Iterable<BroadcastSummary> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every broadcast from the given page on, fetching pages as the loop goes. */
  public Iterable<BroadcastSummary> listAll(ListOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<BroadcastSummary> list(Map<String, String> query) {
    return http.send(Transport.get("/broadcasts", Page.of(BroadcastSummary::new)).query(query));
  }

  /** Saves a draft. Only the name is needed. */
  public Broadcast create(CreateBroadcastOptions options) {
    return http.send(Transport.post("/broadcasts", Broadcast::new).body(options.body));
  }

  /** One broadcast with its content and stats. */
  public Broadcast get(String id) {
    return http.send(Transport.get(Transport.itemPath("broadcasts", id, ""), Broadcast::new));
  }

  /** Changes a draft, scheduled or paused broadcast. */
  public Broadcast update(String id, UpdateBroadcastOptions options) {
    return http.send(Transport.patch(Transport.itemPath("broadcasts", id, ""), Broadcast::new).body(options.body));
  }

  /** Removes a draft. */
  public Deleted delete(String id) {
    return Deleted.remove(http, Transport.itemPath("broadcasts", id, ""), id);
  }

  /**
   * Sends now, or resumes a paused broadcast. Not retried: a send whose answer was lost may have
   * started, so {@link #get} the broadcast before sending again.
   */
  public SendBroadcastResponse send(String id) {
    return send(id, (String) null);
  }

  /** Schedules the broadcast: ISO 8601 with an offset, at most 30 days ahead. */
  public SendBroadcastResponse schedule(String id, String scheduledAt) {
    return send(id, scheduledAt);
  }

  /** Schedules the broadcast, from an {@link OffsetDateTime}. */
  public SendBroadcastResponse schedule(String id, OffsetDateTime scheduledAt) {
    return send(id, Fields.time(scheduledAt));
  }

  /** Schedules the broadcast, from an {@link Instant}. */
  public SendBroadcastResponse schedule(String id, Instant scheduledAt) {
    return send(id, Fields.time(scheduledAt));
  }

  private SendBroadcastResponse send(String id, String scheduledAt) {
    Map<String, Object> body = new LinkedHashMap<>();
    Fields.put(body, "scheduled_at", scheduledAt);
    return http.send(Transport.post(Transport.itemPath("broadcasts", id, "/send"), SendBroadcastResponse::new).body(body));
  }

  /** Stops a scheduled, sending or paused broadcast. */
  public CancelBroadcastResponse cancel(String id) {
    return http.send(Transport.post(Transport.itemPath("broadcasts", id, "/cancel"), CancelBroadcastResponse::new));
  }
}
