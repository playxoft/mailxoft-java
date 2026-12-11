package com.playxoft.mailxoft;

/** Why an email failed. */
public final class EmailError {
  private final String code;
  private final String message;

  EmailError(JsonObject json) {
    this.code = json.string("code");
    this.message = json.string("message");
  }

  public String getCode() {
    return code;
  }

  public String getMessage() {
    return message;
  }
}
