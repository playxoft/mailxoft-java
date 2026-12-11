package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Addresses to suppress, with reason {@code manual}. */
public final class AddSuppressionsOptions {
  final Map<String, Object> body;

  private AddSuppressionsOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link AddSuppressionsOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** Up to 500 addresses. */
    public Builder emails(String... emails) {
      Fields.put(body, "emails", Fields.list(emails));
      return this;
    }

    /** Up to 500 addresses. */
    public Builder emails(List<String> emails) {
      Fields.put(body, "emails", Fields.list(emails));
      return this;
    }

    public Builder note(String note) {
      Fields.put(body, "note", note);
      return this;
    }

    /** The options. */
    public AddSuppressionsOptions build() {
      return new AddSuppressionsOptions(body);
    }
  }
}
