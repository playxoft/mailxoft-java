package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** A template to save. */
public final class CreateTemplateOptions {
  final Map<String, Object> body;

  private CreateTemplateOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateTemplateOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    public Builder name(String name) {
      Fields.put(body, "name", name);
      return this;
    }

    /** Made from the name when left out. */
    public Builder slug(String slug) {
      Fields.put(body, "slug", slug);
      return this;
    }

    public Builder description(String description) {
      Fields.put(body, "description", description);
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

    public Builder text(String text) {
      Fields.put(body, "text", text);
      return this;
    }

    /** Wrap the HTML in the workspace layout. Default true. */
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

    /** The options. */
    public CreateTemplateOptions build() {
      return new CreateTemplateOptions(body);
    }
  }
}
