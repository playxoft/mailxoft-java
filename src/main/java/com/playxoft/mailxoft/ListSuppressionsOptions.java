package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Filters of the suppression list. */
public final class ListSuppressionsOptions {
  final Map<String, String> query;

  private ListSuppressionsOptions(Map<String, String> query) {
    this.query = Collections.unmodifiableMap(new LinkedHashMap<>(query));
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link ListSuppressionsOptions}. */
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

    /** {@code hard_bounce}, {@code complaint}, {@code unsubscribe} or {@code manual}. */
    public Builder reason(String reason) {
      put("reason", reason);
      return this;
    }

    /** Only addresses that contain this text. */
    public Builder q(String q) {
      put("q", q);
      return this;
    }

    /** The options. */
    public ListSuppressionsOptions build() {
      return new ListSuppressionsOptions(query);
    }
  }
}
