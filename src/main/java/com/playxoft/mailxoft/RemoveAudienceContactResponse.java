package com.playxoft.mailxoft;

/** The answer of removing a contact from an audience. */
public final class RemoveAudienceContactResponse {
  private final String audienceId;
  private final String contactId;
  private final boolean removed;

  RemoveAudienceContactResponse(JsonObject json) {
    this.audienceId = json.string("audience_id");
    this.contactId = json.string("contact_id");
    this.removed = json.bool("removed");
  }

  public String getAudienceId() {
    return audienceId;
  }

  public String getContactId() {
    return contactId;
  }

  public boolean isRemoved() {
    return removed;
  }
}
