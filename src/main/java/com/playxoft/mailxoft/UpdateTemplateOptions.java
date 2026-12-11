package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** Changes to a template. A change to the subject, HTML, text or samples saves a new version. */
public final class UpdateTemplateOptions {
  final Map<String, Object> body;

  private UpdateTemplateOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateTemplateOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    public Builder slug(String slug) {
      Fields.put(body, "slug", slug);
      return this;
    }

    /** Null clears it. */
    public Builder description(String description) {
      Fields.putNullable(body, "description", description);
      return this;
    }

    public Builder subject(String subject) {
      Fields.put(body, "subject", subject);
      return this;
    }

    public Builder html(String html) {
      Fields.put(body, "html", html);
      return this;
    }

    /** Null makes the plain text from the HTML at send time. */
    public Builder text(String text) {
      Fields.putNullable(body, "text", text);
      return this;
    }

    public Builder useLayout(boolean useLayout) {
      Fields.put(body, "use_layout", useLayout);
      return this;
    }

    /** Sample values for previews, by variable name. */
    public Builder samples(Map<String, String> samples) {
      Fields.put(body, "samples", samples == null ? null : new LinkedHashMap<String, Object>(samples));
      return this;
    }

    /** Adds one sample value. */
    public Builder sample(String name, String value) {
      Fields.putEntry(body, "samples", name, value);
      return this;
    }

    /** The version your change is based on: a newer one answers {@code conflict}. */
    public Builder baseVersion(int baseVersion) {
      Fields.put(body, "base_version", baseVersion);
      return this;
    }

    /** The options. */
    public UpdateTemplateOptions build() {
      return new UpdateTemplateOptions(body);
    }
  }
}
