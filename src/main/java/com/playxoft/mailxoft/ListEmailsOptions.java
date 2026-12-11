package com.playxoft.mailxoft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Filters of the email list. Newest emails come first. */
public final class ListEmailsOptions {
  final Map<String, String> query;

  private ListEmailsOptions(Map<String, String> query) {
    this.query = Collections.unmodifiableMap(new LinkedHashMap<>(query));
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link ListEmailsOptions}. */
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

    /** Only emails with this status, e.g. {@code bounced}. */
    public Builder status(String status) {
      put("status", status);
      return this;
    }

    /** Only emails with this tag, as {@code name:value}, e.g. {@code type:auth}. */
    public Builder tag(String tag) {
      put("tag", tag);
      return this;
    }

    /** Only emails created at or after this date or time, e.g. 2026-12-01. */
    public Builder fromDate(String fromDate) {
      put("from_date", fromDate);
      return this;
    }

    /** True: opened at least once. False: sent with open tracking and never opened. */
    public Builder opened(boolean opened) {
      put("opened", String.valueOf(opened));
      return this;
    }

    /** True: at least one link click. False: sent with click tracking and no click. */
    public Builder clicked(boolean clicked) {
      put("clicked", String.valueOf(clicked));
      return this;
    }

    /** The options. */
    public ListEmailsOptions build() {
      return new ListEmailsOptions(query);
    }
  }
}
