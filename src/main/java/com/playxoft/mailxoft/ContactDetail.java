package com.playxoft.mailxoft;

import java.util.List;

/** A contact with its audiences. */
public final class ContactDetail extends Contact {
  private final List<Membership> audiences;

  ContactDetail(JsonObject json) {
    super(json);
    this.audiences = json.list("audiences", Membership::new);
  }

  public List<Membership> getAudiences() {
    return audiences;
  }

  /** An audience the contact is in. */
  public static final class Membership {
    private final String id;
    private final String name;
    private final boolean subscribed;

    Membership(JsonObject json) {
      this.id = json.string("id");
      this.name = json.string("name");
      this.subscribed = json.bool("subscribed");
    }

    public String getId() {
      return id;
    }

    public String getName() {
      return name;
    }

    /** False after the contact left the audience. */
    public boolean isSubscribed() {
      return subscribed;
    }
  }
}
