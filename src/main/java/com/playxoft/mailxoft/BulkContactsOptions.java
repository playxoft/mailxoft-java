package com.playxoft.mailxoft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Contacts to create or update in one call. */
public final class BulkContactsOptions {
  final Map<String, Object> body;

  private BulkContactsOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link BulkContactsOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** The contacts: up to 500 (and 1 MB) per call. */
    public Builder contacts(List<ContactInput> contacts) {
      if (contacts == null) {
        body.remove("contacts");
        return this;
      }
      List<Object> list = new ArrayList<>();
      for (ContactInput contact : contacts) {
        list.add(contact.body);
      }
      body.put("contacts", list);
      return this;
    }

    /** Adds one contact. */
    @SuppressWarnings("unchecked") // Only this builder puts lists in this field.
    public Builder contact(ContactInput contact) {
      Object current = body.get("contacts");
      List<Object> list = current instanceof List ? new ArrayList<>((List<Object>) current) : new ArrayList<>();
      list.add(contact.body);
      body.put("contacts", list);
      return this;
    }

    /** An audience to add every contact to. */
    public Builder audienceId(String audienceId) {
      Fields.put(body, "audience_id", audienceId);
      return this;
    }

    /** {@code update} (the default: fill in names and merge fields) or {@code skip} (leave existing contacts alone). */
    public Builder onDuplicate(String onDuplicate) {
      Fields.put(body, "on_duplicate", onDuplicate);
      return this;
    }

    /** The options. */
    public BulkContactsOptions build() {
      return new BulkContactsOptions(body);
    }
  }
}
