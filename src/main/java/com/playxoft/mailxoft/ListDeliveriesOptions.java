package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Filters of an endpoint's deliveries. */
public final class ListDeliveriesOptions {
  final Map<String, String> query;

  private ListDeliveriesOptions(Map<String, String> query) {
    this.query = Collections.unmodifiableMap(new LinkedHashMap<>(query));
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link ListDeliveriesOptions}. */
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

    /** {@code pending}, {@code succeeded} or {@code failed}. */
    public Builder status(String status) {
      put("status", status);
      return this;
    }

    /** The options. */
    public ListDeliveriesOptions build() {
      return new ListDeliveriesOptions(query);
    }
  }
}
