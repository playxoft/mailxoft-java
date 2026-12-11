package com.playxoft.mailxoft;

/** The answer of every delete. */
public final class Deleted {
  private final String id;
  private final boolean deleted;

  Deleted(JsonObject json) {
    this(json.string("id"), json.bool("deleted"));
  }

  Deleted(String id, boolean deleted) {
    this.id = id;
    this.deleted = deleted;
  }

  public String getId() {
    return id;
  }

  public boolean isDeleted() {
    return deleted;
  }

  /**
   * A DELETE. When an earlier try got no answer it may have deleted the item already, so
   * not_found then counts as done.
   */
  static Deleted remove(Transport http, String path, String id) {
    return http.send(Transport.delete(path, Deleted::new)
        .afterLostAnswer(err -> ErrorCode.NOT_FOUND.equals(err.getCode()) ? new Deleted(id, true) : null));
  }
}
