package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Filters of the contact list. */
public final class ListContactsOptions {
  final Map<String, String> query;

  private ListContactsOptions(Map<String, String> query) {
    this.query = Collections.unmodifiableMap(new LinkedHashMap<>(query));
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link ListContactsOptions}. */
  public static final class Builder {
    private final Map<String, String> query = new LinkedHashMap<>();

    private Builder() {}

    private void put(String name, String value) {
      if (value == null) {
        query.remove(name);
      } else {
        query.put(name, value);
      }
    }

    /** The page size, 1 to 100. Default 50. */
    public Builder limit(int limit) {
      put("limit", String.valueOf(limit));
      return this;
    }

    /** The next cursor of the previous page. */
    public Builder cursor(String cursor) {
      put("cursor", cursor);
      return this;
    }

    /** Only contacts in this audience. */
    public Builder audienceId(String audienceId) {
      put("audience_id", audienceId);
      return this;
    }

    /** {@code all}, {@code subscribed} or {@code unsubscribed}. Subscribed: would get a broadcast. */
    public Builder status(String status) {
      put("status", status);
      return this;
    }

    /** Searches the email, first name and last name. */
    public Builder q(String q) {
      put("q", q);
      return this;
    }

    /** The options. */
    public ListContactsOptions build() {
      return new ListContactsOptions(query);
    }
  }
}
