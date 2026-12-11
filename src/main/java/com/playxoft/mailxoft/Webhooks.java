package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/**
 * Webhook endpoints ({@code /v1/webhooks}), and {@code verify} for the events they get. Managing
 * endpoints needs a full access key; verifying needs none (see {@link WebhookVerifier}).
 */
public final class Webhooks {
  private final Transport http;

  Webhooks(Transport http) {
    this.http = http;
  }

  /** The first page of endpoints, newest first. */
  public Page<WebhookEndpoint> list() {
    return list(Collections.emptyMap());
  }

  /** One page of endpoints, newest first. */
  public Page<WebhookEndpoint> list(ListOptions options) {
    return list(options.query);
  }

  /** Every endpoint, fetching pages as the loop goes. */
  public Iterable<WebhookEndpoint> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every endpoint from the given page on, fetching pages as the loop goes. */
  public Iterable<WebhookEndpoint> listAll(ListOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<WebhookEndpoint> list(Map<String, String> query) {
    return http.send(Transport.get("/webhooks", Page.of(WebhookEndpoint::new)).query(query));
  }

  /** Adds an endpoint. The answer has the signing secret, shown only this once. */
  public CreatedWebhookEndpoint create(CreateWebhookOptions options) {
    return http.send(Transport.post("/webhooks", CreatedWebhookEndpoint::new).body(options.body));
  }

  /** One endpoint. */
  public WebhookEndpoint get(String id) {
    return http.send(Transport.get(Transport.itemPath("webhooks", id, ""), WebhookEndpoint::new));
  }

  /** Changes an endpoint's URL, events, description or enabled flag. */
  public WebhookEndpoint update(String id, UpdateWebhookOptions options) {
    return http.send(Transport.patch(Transport.itemPath("webhooks", id, ""), WebhookEndpoint::new).body(options.body));
  }

  /** Removes an endpoint. */
  public Deleted delete(String id) {
    return Deleted.remove(http, Transport.itemPath("webhooks", id, ""), id);
  }

  /** Makes a new signing secret. The old one stops working at once. */
  public RotatedWebhookSecret rotateSecret(String id) {
    return http.send(Transport.post(Transport.itemPath("webhooks", id, "/rotate-secret"), RotatedWebhookSecret::new));
  }

  /** Sends one test event now and reports how it went. */
  public WebhookTestResult test(String id) {
    return http.send(Transport.post(Transport.itemPath("webhooks", id, "/test"), WebhookTestResult::new));
  }

  /** The first page of the endpoint's deliveries, newest first. */
  public Page<WebhookDelivery> deliveries(String id) {
    return deliveries(id, ListDeliveriesOptions.builder().build());
  }

  /** One page of the endpoint's deliveries, newest first. */
  public Page<WebhookDelivery> deliveries(String id, ListDeliveriesOptions options) {
    return http.send(Transport.get(Transport.itemPath("webhooks", id, "/deliveries"), Page.of(WebhookDelivery::new))
        .query(options.query));
  }

  /** One delivery with its payload and the start of the endpoint's answer. */
  public WebhookDeliveryDetail delivery(String id, String deliveryId) {
    return http.send(Transport.get(deliveryPath(id, deliveryId, ""), WebhookDeliveryDetail::new));
  }

  /** Queues the same payload again (same event ID). */
  public RetriedWebhookDelivery retryDelivery(String id, String deliveryId) {
    return http.send(Transport.post(deliveryPath(id, deliveryId, "/retry"), RetriedWebhookDelivery::new));
  }

  private static String deliveryPath(String id, String deliveryId, String action) {
    String delivery = Fields.encode(Fields.requireId(deliveryId, "The delivery ID"));
    return Transport.itemPath("webhooks", id, "/deliveries/" + delivery + action);
  }

  /** Same as {@link WebhookVerifier#verify(String, String, String)}. */
  public WebhookEvent verify(String payload, String signatureHeader, String secret) {
    return WebhookVerifier.verify(payload, signatureHeader, secret);
  }

  /** Same as {@link WebhookVerifier#verify(byte[], String, String)}. */
  public WebhookEvent verify(byte[] payload, String signatureHeader, String secret) {
    return WebhookVerifier.verify(payload, signatureHeader, secret);
  }

  /** Same as {@link WebhookVerifier#verify(byte[], Map, String)}. */
  public WebhookEvent verify(byte[] payload, Map<String, ?> headers, String secret) {
    return WebhookVerifier.verify(payload, headers, secret);
  }

  /** Same as {@link WebhookVerifier#verify(String, Map, String)}. */
  public WebhookEvent verify(String payload, Map<String, ?> headers, String secret) {
    return WebhookVerifier.verify(payload, headers, secret);
  }
}
