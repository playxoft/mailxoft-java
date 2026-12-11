package com.playxoft.mailxoft;

/** The answer of a domain delete. */
public final class DeleteDomainResponse {
  private final String id;
  private final boolean deleted;
  private final String note;

  DeleteDomainResponse(JsonObject json) {
    this.id = json.string("id");
    this.deleted = json.bool("deleted");
    this.note = json.string("note");
  }

  public String getId() {
    return id;
  }

  public boolean isDeleted() {
    return deleted;
  }

  /** Set when the Amazon SES identity could not be removed. */
  public String getNote() {
    return note;
  }
}
