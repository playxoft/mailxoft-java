package com.playxoft.mailxoft;

import java.util.List;

/** The answer of an address check. */
public final class ValidateEmailResponse {
  private final String email;
  private final boolean valid;
  private final List<String> reasons;
  private final Checks checks;
  private final String suggestion;

  ValidateEmailResponse(JsonObject json) {
    this.email = json.string("email");
    this.valid = json.bool("valid");
    this.reasons = json.strings("reasons");
    this.checks = json.object("checks", Checks::new);
    this.suggestion = json.string("suggestion");
  }

  /** The bare, lowercased address when it could be read, else the input. */
  public String getEmail() {
    return email;
  }

  public boolean isValid() {
    return valid;
  }

  /** Why it is not valid: {@code invalid_syntax}, {@code no_mx}, {@code null_mx}, {@code disposable}, {@code role} or {@code suppressed}. */
  public List<String> getReasons() {
    return reasons;
  }

  public Checks getChecks() {
    return checks;
  }

  /** A likely fix for a typo, e.g. the domain gmail.com for gmial.com. Null when none. */
  public String getSuggestion() {
    return suggestion;
  }

  /** The checks behind the answer. */
  public static final class Checks {
    private final boolean syntax;
    private final Boolean mx;
    private final boolean disposable;
    private final boolean role;
    private final boolean suppressed;

    Checks(JsonObject json) {
      this.syntax = json.bool("syntax");
      this.mx = json.boolOrNull("mx");
      this.disposable = json.bool("disposable");
      this.role = json.bool("role");
      this.suppressed = json.bool("suppressed");
    }

    public boolean isSyntax() {
      return syntax;
    }

    /** Null when DNS could not be checked. */
    public Boolean getMx() {
      return mx;
    }

    public boolean isDisposable() {
      return disposable;
    }

    public boolean isRole() {
      return role;
    }

    public boolean isSuppressed() {
      return suppressed;
    }
  }
}
