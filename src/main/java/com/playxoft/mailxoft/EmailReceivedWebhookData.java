package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** The data of email.received (inbound email). Links work for 7 days. */
public final class EmailReceivedWebhookData {
  private final String id;
  private final String from;
  private final List<String> to;
  private final List<String> cc;
  private final String subject;
  private final String text;
  private final String html;
  private final String htmlUrl;
  private final List<Attachment> attachments;
  private final String spamVerdict;
  private final String virusVerdict;
  private final Instant receivedAt;
  private final boolean test;

  EmailReceivedWebhookData(JsonObject json) {
    this.id = json.string("id");
    this.from = json.string("from");
    this.to = json.strings("to");
    this.cc = json.strings("cc");
    this.subject = json.string("subject");
    this.text = json.string("text");
    this.html = json.string("html");
    this.htmlUrl = json.string("html_url");
    this.attachments = json.list("attachments", Attachment::new);
    this.spamVerdict = json.string("spam_verdict");
    this.virusVerdict = json.string("virus_verdict");
    this.receivedAt = json.instant("received_at");
    this.test = json.bool("test");
  }

  /** The inbound email ID ({@code inm_...}). */
  public String getId() {
    return id;
  }

  public String getFrom() {
    return from;
  }

  /** The address this copy was delivered to first, then the other To recipients. */
  public List<String> getTo() {
    return to;
  }

  public List<String> getCc() {
    return cc;
  }

  public String getSubject() {
    return subject;
  }

  public String getText() {
    return text;
  }

  /** Null when it was over 50 KB: download it from the HTML URL. */
  public String getHtml() {
    return html;
  }

  public String getHtmlUrl() {
    return htmlUrl;
  }

  public List<Attachment> getAttachments() {
    return attachments;
  }

  /** {@code pass}, {@code fail}, {@code gray} or {@code processing_failed}; null for mail received through Cloudflare Email Routing. */
  public String getSpamVerdict() {
    return spamVerdict;
  }

  /** Like the spam verdict. */
  public String getVirusVerdict() {
    return virusVerdict;
  }

  public Instant getReceivedAt() {
    return receivedAt;
  }

  public boolean isTest() {
    return test;
  }

  /** A file of the email, with a signed download link. */
  public static final class Attachment {
    private final String filename;
    private final String contentType;
    private final long size;
    private final String url;

    Attachment(JsonObject json) {
      this.filename = json.string("filename");
      this.contentType = json.string("content_type");
      this.size = json.longValue("size");
      this.url = json.string("url");
    }

    public String getFilename() {
      return filename;
    }

    public String getContentType() {
      return contentType;
    }

    public long getSize() {
      return size;
    }

    public String getUrl() {
      return url;
    }
  }
}
