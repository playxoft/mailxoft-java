package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.Map;

/** Templates ({@code /v1/templates}). Templates can be found by ID or slug. Needs a full access key. */
public final class Templates {
  private final Transport http;

  Templates(Transport http) {
    this.http = http;
  }

  /** The first page of templates, newest first. */
  public Page<TemplateSummary> list() {
    return list(Collections.emptyMap());
  }

  /** One page of templates, newest first. */
  public Page<TemplateSummary> list(ListOptions options) {
    return list(options.query);
  }

  /** Every template, fetching pages as the loop goes. */
  public Iterable<TemplateSummary> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every template from the given page on, fetching pages as the loop goes. */
  public Iterable<TemplateSummary> listAll(ListOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<TemplateSummary> list(Map<String, String> query) {
    return http.send(Transport.get("/templates", Page.of(TemplateSummary::new)).query(query));
  }

  /** Saves a new template. */
  public Template create(CreateTemplateOptions options) {
    return http.send(Transport.post("/templates", Template::new).body(options.body));
  }

  /** One template, by ID ({@code tpl_...}) or slug. */
  public Template get(String idOrSlug) {
    return http.send(Transport.get(Transport.itemPath("templates", idOrSlug, ""), Template::new));
  }

  /** Changes a template. A change to the subject, HTML, text or samples saves a new version. */
  public Template update(String idOrSlug, UpdateTemplateOptions options) {
    return http.send(Transport.patch(Transport.itemPath("templates", idOrSlug, ""), Template::new).body(options.body));
  }

  /** Removes a template. */
  public Deleted delete(String idOrSlug) {
    return Deleted.remove(http, Transport.itemPath("templates", idOrSlug, ""), idOrSlug);
  }

  /** Renders the current version with its sample values, without sending. */
  public RenderedTemplate render(String idOrSlug) {
    return render(idOrSlug, RenderTemplateOptions.builder().build());
  }

  /** Renders the current version like a send would, without sending. Safe to retry. */
  public RenderedTemplate render(String idOrSlug, RenderTemplateOptions options) {
    return http.send(Transport.post(Transport.itemPath("templates", idOrSlug, "/render"), RenderedTemplate::new)
        .body(options.body)
        .safeToRetry());
  }
}
