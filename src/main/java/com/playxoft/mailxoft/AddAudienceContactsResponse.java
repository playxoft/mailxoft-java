package com.playxoft.mailxoft;

/** The answer of adding contacts to an audience. */
public final class AddAudienceContactsResponse {
  private final int added;
  private final int created;

  AddAudienceContactsResponse(JsonObject json) {
    this.added = json.integer("added");
    this.created = json.integer("created");
  }

  public int getAdded() {
    return added;
  }

  /** Emails that were not contacts yet and became contacts. */
  public int getCreated() {
    return created;
  }
}
