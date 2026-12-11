package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Contacts to add to an audience: up to 500 in all. Emails that are not contacts yet become contacts. */
public final class AddAudienceContactsOptions {
  final Map<String, Object> body;

  private AddAudienceContactsOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link AddAudienceContactsOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder contactIds(String... contactIds) {
      Fields.put(body, "contact_ids", Fields.list(contactIds));
      return this;
    }

    public Builder contactIds(List<String> contactIds) {
      Fields.put(body, "contact_ids", Fields.list(contactIds));
      return this;
    }

    public Builder emails(String... emails) {
      Fields.put(body, "emails", Fields.list(emails));
      return this;
    }

    public Builder emails(List<String> emails) {
      Fields.put(body, "emails", Fields.list(emails));
      return this;
    }

    /** The options. */
    public AddAudienceContactsOptions build() {
      return new AddAudienceContactsOptions(body);
    }
  }
}
