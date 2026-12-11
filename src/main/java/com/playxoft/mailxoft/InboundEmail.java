package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** A received email with its body and download links. */
public final class InboundEmail extends InboundEmailSummary {
  private final List<String> cc;
  private final String replyTo;
  private final String messageId;
  private final String inReplyTo;
  private final String text;
  private final String html;
  private final String htmlUrl;
  private final String rawUrl;
  private final List<Attachment> attachments;
  private final Instant linksExpireAt;
  private final boolean bodyDeleted;
  private final Instant readAt;
  private final Instant forwardedAt;

  InboundEmail(JsonObject json) {
    super(json);
    this.cc = json.strings("cc");
    this.replyTo = json.string("reply_to");
    this.messageId = json.string("message_id");
    this.inReplyTo = json.string("in_reply_to");
    this.text = json.string("text");
    this.html = json.string("html");
    this.htmlUrl = json.string("html_url");
    this.rawUrl = json.string("raw_url");
    this.attachments = json.list("attachments", Attachment::new);
    this.linksExpireAt = json.instant("links_expire_at");
    this.bodyDeleted = json.bool("body_deleted");
    this.readAt = json.instant("read_at");
    this.forwardedAt = json.instant("forwarded_at");
  }

  public List<String> getCc() {
    return cc;
  }

  public String getReplyTo() {
    return replyTo;
  }

  public String getMessageId() {
    return messageId;
  }

  public String getInReplyTo() {
    return inReplyTo;
  }

  public String getText() {
    return text;
  }

  /** Null when over 50 KB: download it from the HTML URL. */
  public String getHtml() {
    return html;
  }

  public String getHtmlUrl() {
    return htmlUrl;
  }

  /** Downloads the whole message (.eml). */
  public String getRawUrl() {
    return rawUrl;
  }

  public List<Attachment> getAttachments() {
    return attachments;
  }

  /** When the links stop working (one hour). */
  public Instant getLinksExpireAt() {
    return linksExpireAt;
  }

  public boolean isBodyDeleted() {
    return bodyDeleted;
  }

  public Instant getReadAt() {
    return readAt;
  }

  public Instant getForwardedAt() {
    return forwardedAt;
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
