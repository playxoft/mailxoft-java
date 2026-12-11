package com.playxoft.mailxoft;

/** The data of contact.unsubscribed. Test events carry only the test flag, so check it first. */
public final class ContactUnsubscribedWebhookData {
  private final String contactId;
  private final String email;
  private final String audienceId;
  private final String broadcastId;
  private final String emailId;
  private final String source;
  private final boolean test;

  ContactUnsubscribedWebhookData(JsonObject json) {
    this.contactId = json.string("contact_id");
    this.email = json.string("email");
    this.audienceId = json.string("audience_id");
    this.broadcastId = json.string("broadcast_id");
    this.emailId = json.string("email_id");
    this.source = json.string("source");
    this.test = json.bool("test");
  }

  public String getContactId() {
    return contactId;
  }

  public String getEmail() {
    return email;
  }

  /** The audience the contact left, or null when they left every email of the workspace. */
  public String getAudienceId() {
    return audienceId;
  }

  /** The broadcast whose unsubscribe link or button was used, if any. */
  public String getBroadcastId() {
    return broadcastId;
  }

  /** That broadcast's email to the contact, if it is still in the logs. */
  public String getEmailId() {
    return emailId;
  }

  /** {@code page} (the hosted unsubscribe page) or {@code one_click} (the mail app's button). */
  public String getSource() {
    return source;
  }

  public boolean isTest() {
    return test;
  }
}
