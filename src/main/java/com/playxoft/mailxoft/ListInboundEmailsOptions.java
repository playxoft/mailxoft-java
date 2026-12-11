package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Filters of the received email list. */
public final class ListInboundEmailsOptions {
  final Map<String, String> query;

  private ListInboundEmailsOptions(Map<String, String> query) {
    this.query = Collections.unmodifiableMap(new LinkedHashMap<>(query));
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link ListInboundEmailsOptions}. */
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

    /** Only emails to this inbound address. */
    public Builder addressId(String addressId) {
      put("address_id", addressId);
      return this;
    }

    /** True: only unread. False: only read. */
    public Builder unread(boolean unread) {
      put("unread", String.valueOf(unread));
      return this;
    }

    /** Searches the sender and subject. */
    public Builder q(String q) {
      put("q", q);
      return this;
    }

    /** The options. */
    public ListInboundEmailsOptions build() {
      return new ListInboundEmailsOptions(query);
    }
  }
}
