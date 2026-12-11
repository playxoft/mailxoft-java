package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** Values to render a template with. */
public final class RenderTemplateOptions {
  final Map<String, Object> body;

  private RenderTemplateOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link RenderTemplateOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** Values for the template. */
    public Builder variables(Map<String, ?> variables) {
      Fields.put(body, "variables", variables == null ? null : new LinkedHashMap<String, Object>(variables));
      return this;
    }

    /** Adds one template value. */
    public Builder variable(String name, Object value) {
      Fields.putEntry(body, "variables", name, value);
      return this;
    }

    /** Replaces the template's subject, as on a send. */
    public Builder subject(String subject) {
      Fields.put(body, "subject", subject);
      return this;
    }

    /** The options. */
    public RenderTemplateOptions build() {
      return new RenderTemplateOptions(body);
    }
  }
}
