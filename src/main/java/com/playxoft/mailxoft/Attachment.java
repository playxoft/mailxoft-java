package com.playxoft.mailxoft;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A file sent with an email.
 *
 * <pre>{@code
 * Attachment.of("invoice.pdf", Files.readAllBytes(path), "application/pdf")
 * }</pre>
 */
public final class Attachment {
  private final String filename;
  private final String content;
  private final String contentType;

  private Attachment(String filename, String content, String contentType) {
    this.filename = Fields.requireId(filename, "The attachment filename");
    if (content == null) {
      throw new IllegalArgumentException("Mailxoft: the attachment content is required.");
    }
    this.content = content;
    this.contentType = contentType;
  }

  /** A file from its bytes. The SDK base64 encodes them. */
  public static Attachment of(String filename, byte[] content) {
    return of(filename, content, null);
  }

  /** A file from its bytes, with a content type such as {@code application/pdf}. */
  public static Attachment of(String filename, byte[] content, String contentType) {
    if (content == null) {
      throw new IllegalArgumentException("Mailxoft: the attachment content is required.");
    }
    return new Attachment(filename, Base64.getEncoder().encodeToString(content), contentType);
  }

  /** A file that is already base64 encoded. */
  public static Attachment fromBase64(String filename, String base64Content, String contentType) {
    return new Attachment(filename, base64Content, contentType);
  }

  public String getFilename() {
    return filename;
  }

  /** The file, base64 encoded. */
  public String getContent() {
    return content;
  }

  /** The content type, or null to let Mailxoft guess it from the filename. */
  public String getContentType() {
    return contentType;
  }

  Map<String, Object> toJson() {
    Map<String, Object> json = new LinkedHashMap<>();
    json.put("filename", filename);
    json.put("content", content);
    if (contentType != null) {
      json.put("content_type", contentType);
    }
    return json;
  }
}
