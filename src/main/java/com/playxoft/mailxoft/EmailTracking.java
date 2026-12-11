package com.playxoft.mailxoft;

import java.time.Instant;

/** An email's open and click totals. */
public final class EmailTracking {
  private final Totals opens;
  private final Totals clicks;

  EmailTracking(JsonObject json) {
    this.opens = json.object("opens", Totals::new);
    this.clicks = json.object("clicks", Totals::new);
  }

  public Totals getOpens() {
    return opens;
  }

  public Totals getClicks() {
    return clicks;
  }

  /** Opens or clicks of one email. The count includes the machine count. */
  public static final class Totals {
    private final boolean enabled;
    private final int count;
    private final int machineCount;
    private final Instant firstAt;
    private final Instant lastAt;

    Totals(JsonObject json) {
      this.enabled = json.bool("enabled");
      this.count = json.integer("count");
      this.machineCount = json.integer("machine_count");
      this.firstAt = json.instant("first_at");
      this.lastAt = json.instant("last_at");
    }

    /** Whether tracking was on for the email. */
    public boolean isEnabled() {
      return enabled;
    }

    public int getCount() {
      return count;
    }

    /** Opens or clicks that look automatic (privacy proxies, link scanners). */
    public int getMachineCount() {
      return machineCount;
    }

    public Instant getFirstAt() {
      return firstAt;
    }

    public Instant getLastAt() {
      return lastAt;
    }
  }
}
