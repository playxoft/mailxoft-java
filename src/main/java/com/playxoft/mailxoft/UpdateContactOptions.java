package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** Changes to a contact. */
public final class UpdateContactOptions {
  final Map<String, Object> body;

  private UpdateContactOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateContactOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** Null clears it. */
    public Builder firstName(String firstName) {
      Fields.putNullable(body, "first_name", firstName);
      return this;
    }

    /** Null clears it. */
    public Builder lastName(String lastName) {
      Fields.putNullable(body, "last_name", lastName);
      return this;
    }

    /** Replaces all custom fields. Null removes them. */
    public Builder fields(Map<String, String> fields) {
      Fields.putNullable(body, "fields", fields == null ? null : new LinkedHashMap<String, Object>(fields));
      return this;
    }

    /** Sets one custom field (and replaces all fields with the ones set here). */
    public Builder field(String name, String value) {
      Fields.putEntry(body, "fields", name, value);
      return this;
    }

    /** The options. */
    public UpdateContactOptions build() {
      return new UpdateContactOptions(body);
    }
  }
}
