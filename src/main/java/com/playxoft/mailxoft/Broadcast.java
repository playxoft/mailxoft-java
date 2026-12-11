package com.playxoft.mailxoft;

/** A broadcast with its content and stats. */
public final class Broadcast extends BroadcastSummary {
  private final String html;
  private final String text;
  private final Stats stats;

  Broadcast(JsonObject json) {
    super(json);
    this.html = json.string("html");
    this.text = json.string("text");
    this.stats = json.object("stats", Stats::new);
  }

  public String getHtml() {
    return html;
  }

  public String getText() {
    return text;
  }

  public Stats getStats() {
    return stats;
  }

  /** What happened to the broadcast's emails. */
  public static final class Stats {
    private final int recipients;
    private final int pending;
    private final int sent;
    private final int delivered;
    private final int bounced;
    private final int complained;
    private final int opened;
    private final int clicked;
    private final int unsubscribed;
    private final int failed;

    Stats(JsonObject json) {
      this.recipients = json.integer("recipients");
      this.pending = json.integer("pending");
      this.sent = json.integer("sent");
      this.delivered = json.integer("delivered");
      this.bounced = json.integer("bounced");
      this.complained = json.integer("complained");
      this.opened = json.integer("opened");
      this.clicked = json.integer("clicked");
      this.unsubscribed = json.integer("unsubscribed");
      this.failed = json.integer("failed");
    }

    public int getRecipients() {
      return recipients;
    }

    public int getPending() {
      return pending;
    }

    public int getSent() {
      return sent;
    }

    public int getDelivered() {
      return delivered;
    }

    public int getBounced() {
      return bounced;
    }

    public int getComplained() {
      return complained;
    }

    public int getOpened() {
      return opened;
    }

    public int getClicked() {
      return clicked;
    }

    public int getUnsubscribed() {
      return unsubscribed;
    }

    public int getFailed() {
      return failed;
    }
  }
}
