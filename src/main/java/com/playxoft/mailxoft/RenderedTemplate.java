package com.playxoft.mailxoft;

/** A template rendered like a send would, without sending. */
public final class RenderedTemplate {
  private final String subject;
  private final String html;
  private final String text;
  private final int version;

  RenderedTemplate(JsonObject json) {
    this.subject = json.string("subject");
    this.html = json.string("html");
    this.text = json.string("text");
    this.version = json.integer("version");
  }

  public String getSubject() {
    return subject;
  }

  public String getHtml() {
    return html;
  }

  public String getText() {
    return text;
  }

  public int getVersion() {
    return version;
  }
}
