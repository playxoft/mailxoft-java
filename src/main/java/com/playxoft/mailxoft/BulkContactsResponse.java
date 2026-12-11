package com.playxoft.mailxoft;

/** The answer of a bulk import. */
public final class BulkContactsResponse {
  private final int created;
  private final int updated;
  private final int skipped;

  BulkContactsResponse(JsonObject json) {
    this.created = json.integer("created");
    this.updated = json.integer("updated");
    this.skipped = json.integer("skipped");
  }

  public int getCreated() {
    return created;
  }

  public int getUpdated() {
    return updated;
  }

  public int getSkipped() {
    return skipped;
  }
}
