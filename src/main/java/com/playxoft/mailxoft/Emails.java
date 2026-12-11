package com.playxoft.mailxoft;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Sends and reads emails ({@code /v1/emails}). */
public final class Emails {
  private final Transport http;

  Emails(Transport http) {
    this.http = http;
  }

  /**
   * Sends one email. {@code POST /v1/emails}. Answers right away with status {@code queued} (or
   * {@code scheduled}). The SDK adds a random Idempotency-Key, so its retries never send twice.
   */
  public SendEmailResponse send(SendEmailOptions email) {
    return send(email, null);
  }

  /** Like {@link #send(SendEmailOptions)}, with your own idempotency key. */
  public SendEmailResponse send(SendEmailOptions email, RequestOptions options) {
    return http.send(Transport.post("/emails", SendEmailResponse::new)
        .body(email.body)
        .idempotencyKey(RequestOptions.keyOf(options)));
  }

  /**
   * Sends up to 100 emails. {@code POST /v1/emails/batch}. If one is refused, none are sent. The
   * batch counts as one request toward the workspace's requests per second limit.
   */
  public BatchSendResponse batch(List<SendEmailOptions> emails) {
    return batch(emails, null);
  }

  /** Like {@link #batch(List)}, with your own idempotency key. */
  public BatchSendResponse batch(List<SendEmailOptions> emails, RequestOptions options) {
    List<Object> body = new ArrayList<>();
    for (SendEmailOptions email : emails) {
      body.add(email.body);
    }
    return http.send(Transport.post("/emails/batch", BatchSendResponse::new)
        .body(body)
        .idempotencyKey(RequestOptions.keyOf(options)));
  }

  /** One email with its body, recipients and event timeline. {@code GET /v1/emails/{id}}. */
  public EmailDetail get(String id) {
    return http.send(Transport.get(Transport.itemPath("emails", id, ""), EmailDetail::new));
  }

  /** The first page of emails, newest first. {@code GET /v1/emails}. */
  public Page<EmailSummary> list() {
    return list(Collections.emptyMap());
  }

  /** One page of emails that match the filters, newest first. */
  public Page<EmailSummary> list(ListEmailsOptions options) {
    return list(options.query);
  }

  /** Every email, fetching pages as the loop goes. */
  public Iterable<EmailSummary> listAll() {
    return Page.all(Collections.emptyMap(), this::list);
  }

  /** Every email that matches the filters, fetching pages as the loop goes. */
  public Iterable<EmailSummary> listAll(ListEmailsOptions options) {
    return Page.all(options.query, this::list);
  }

  private Page<EmailSummary> list(Map<String, String> query) {
    return http.send(Transport.get("/emails", Page.of(EmailSummary::new)).query(query));
  }

  /** The first page of the email's opens, newest first. {@code GET /v1/emails/{id}/opens}. */
  public Page<EmailOpen> opens(String id) {
    return opens(id, ListOptions.builder().build());
  }

  /** One page of the email's opens, newest first. */
  public Page<EmailOpen> opens(String id, ListOptions options) {
    return http.send(Transport.get(Transport.itemPath("emails", id, "/opens"), Page.of(EmailOpen::new)).query(options.query));
  }

  /** The first page of the email's link clicks, newest first. {@code GET /v1/emails/{id}/clicks}. */
  public Page<EmailClick> clicks(String id) {
    return clicks(id, ListOptions.builder().build());
  }

  /** One page of the email's link clicks, newest first. */
  public Page<EmailClick> clicks(String id, ListOptions options) {
    return http.send(Transport.get(Transport.itemPath("emails", id, "/clicks"), Page.of(EmailClick::new)).query(options.query));
  }

  /**
   * Moves an email that is still {@code scheduled} to a new send time. {@code PATCH /v1/emails/{id}}.
   * Other statuses fail with {@code email_not_reschedulable}.
   */
  public UpdateEmailResponse update(String id, UpdateEmailOptions options) {
    return http.send(Transport.patch(Transport.itemPath("emails", id, ""), UpdateEmailResponse::new).body(options.body));
  }

  /** Same as {@link #update}: the new send time, ISO 8601 with an offset. */
  public UpdateEmailResponse reschedule(String id, String scheduledAt) {
    return update(id, UpdateEmailOptions.builder().scheduledAt(scheduledAt).build());
  }

  /** Same as {@link #update}, from an {@link OffsetDateTime}. */
  public UpdateEmailResponse reschedule(String id, OffsetDateTime scheduledAt) {
    return update(id, UpdateEmailOptions.builder().scheduledAt(scheduledAt).build());
  }

  /** Same as {@link #update}, from an {@link Instant}. */
  public UpdateEmailResponse reschedule(String id, Instant scheduledAt) {
    return update(id, UpdateEmailOptions.builder().scheduledAt(scheduledAt).build());
  }

  /**
   * Cancels an email that is still {@code scheduled}. {@code DELETE /v1/emails/{id}}.
   *
   * <p>If a try got no answer, it may have canceled the email anyway, and the retry then fails with
   * {@code email_not_cancelable}. In that case the email is fetched, and the call succeeds when it
   * is {@code canceled}.
   */
  public CancelEmailResponse cancel(String id) {
    return http.send(Transport.delete(Transport.itemPath("emails", id, ""), CancelEmailResponse::new)
        .afterLostAnswer(err -> {
          if (!ErrorCode.EMAIL_NOT_CANCELABLE.equals(err.getCode())) {
            return null;
          }
          try {
            EmailDetail email = get(id);
            return "canceled".equals(email.getStatus())
                ? new CancelEmailResponse(JsonObject.of(Map.of("id", email.getId(), "status", "canceled")))
                : null;
          } catch (MailxoftException lookupFailed) {
            // The original error is the clearer one to throw.
            return null;
          }
        }));
  }
}
