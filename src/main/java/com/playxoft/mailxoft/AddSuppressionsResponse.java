package com.playxoft.mailxoft;

/** The answer of adding suppressions. */
public final class AddSuppressionsResponse {
  private final int added;
  private final int skipped;

  AddSuppressionsResponse(JsonObject json) {
    this.added = json.integer("added");
    this.skipped = json.integer("skipped");
  }

  public int getAdded() {
    return added;
  }

  public int getSkipped() {
    return skipped;
  }
}
