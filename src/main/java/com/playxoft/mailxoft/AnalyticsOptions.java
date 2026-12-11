package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The range of the analytics: UTC days, both ends included, at most 90 days. */
public final class AnalyticsOptions {
  final Map<String, String> query;

  private AnalyticsOptions(Map<String, String> query) {
    this.query = Collections.unmodifiableMap(new LinkedHashMap<>(query));
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link AnalyticsOptions}. */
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

    /** The first day, e.g. 2026-12-01. Default: 30 days before the last day. */
    public Builder from(String from) {
      put("from", from);
      return this;
    }

    /** The last day. Default: today (UTC). */
    public Builder to(String to) {
      put("to", to);
      return this;
    }

    /** Only emails with this tag, as {@code name:value}. */
    public Builder tag(String tag) {
      put("tag", tag);
      return this;
    }

    /** {@code day} adds the numbers of every day in the range. */
    public Builder groupBy(String groupBy) {
      put("group_by", groupBy);
      return this;
    }

    /** The options. */
    public AnalyticsOptions build() {
      return new AnalyticsOptions(query);
    }
  }
}
