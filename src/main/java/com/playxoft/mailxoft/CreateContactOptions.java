package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A contact to create, or to update when one with the same email exists. */
public final class CreateContactOptions {
  final Map<String, Object> body;

  private CreateContactOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateContactOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder email(String email) {
      Fields.put(body, "email", email);
      return this;
    }

    public Builder firstName(String firstName) {
      Fields.put(body, "first_name", firstName);
      return this;
    }

    public Builder lastName(String lastName) {
      Fields.put(body, "last_name", lastName);
      return this;
    }

    /** Custom fields: up to 50. Keys use letters, numbers and underscores. */
    public Builder fields(Map<String, String> fields) {
      Fields.put(body, "fields", fields == null ? null : new LinkedHashMap<String, Object>(fields));
      return this;
    }

    /** Adds one custom field. */
    public Builder field(String name, String value) {
      Fields.putEntry(body, "fields", name, value);
      return this;
    }

    /** Audiences to add the contact to. */
    public Builder audienceIds(String... audienceIds) {
      Fields.put(body, "audience_ids", Fields.list(audienceIds));
      return this;
    }

    /** Audiences to add the contact to. */
    public Builder audienceIds(List<String> audienceIds) {
      Fields.put(body, "audience_ids", Fields.list(audienceIds));
      return this;
    }

    /** The options. */
    public CreateContactOptions build() {
      return new CreateContactOptions(body);
    }
  }
}
