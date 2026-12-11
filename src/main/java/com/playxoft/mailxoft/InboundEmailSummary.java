package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** A received email in a list. */
public class InboundEmailSummary {
  private final String id;
  private final String addressId;
  private final String from;
  private final List<String> to;
  private final String subject;
  private final int attachmentCount;
  private final long size;
  private final boolean read;
  private final Instant receivedAt;

  InboundEmailSummary(JsonObject json) {
    this.id = json.string("id");
    this.addressId = json.string("address_id");
    this.from = json.string("from");
    this.to = json.strings("to");
    this.subject = json.string("subject");
    this.attachmentCount = json.integer("attachment_count");
    this.size = json.longValue("size");
    this.read = json.bool("read");
    this.receivedAt = json.instant("received_at");
  }

  public String getId() {
    return id;
  }

  public String getAddressId() {
    return addressId;
  }

  public String getFrom() {
    return from;
  }

  public List<String> getTo() {
    return to;
  }

  public String getSubject() {
    return subject;
  }

  public int getAttachmentCount() {
    return attachmentCount;
  }

  public long getSize() {
    return size;
  }

  public boolean isRead() {
    return read;
  }

  public Instant getReceivedAt() {
    return receivedAt;
  }
}
