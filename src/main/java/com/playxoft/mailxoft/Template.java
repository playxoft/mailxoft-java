package com.playxoft.mailxoft;

import java.util.List;

/** A template with its content. */
public final class Template extends TemplateSummary {
  private final String html;
  private final String text;
  private final boolean useLayout;
  private final List<Variable> variables;

  Template(JsonObject json) {
    super(json);
    this.html = json.string("html");
    this.text = json.string("text");
    this.useLayout = json.bool("use_layout");
    this.variables = json.list("variables", Variable::new);
  }

  public String getHtml() {
    return html;
  }

  /** Null when the plain text is made from the HTML at send time. */
  public String getText() {
    return text;
  }

  public boolean isUseLayout() {
    return useLayout;
  }

  public List<Variable> getVariables() {
    return variables;
  }

  /** A {{variable}} used in the template, with its sample value. */
  public static final class Variable {
    private final String name;
    private final String sample;

    Variable(JsonObject json) {
      this.name = json.string("name");
      this.sample = json.string("sample");
    }

    public String getName() {
      return name;
    }

    public String getSample() {
      return sample;
    }
  }
}
