package com.playxoft.mailxoft;

import java.util.List;

/** Sending numbers for a range of UTC days. */
public final class AnalyticsResponse {
  private final String from;
  private final String to;
  private final String tag;
  private final Numbers totals;
  private final List<Day> days;

  AnalyticsResponse(JsonObject json) {
    this.from = json.string("from");
    this.to = json.string("to");
    this.tag = json.string("tag");
    this.totals = json.object("totals", Numbers::new);
    this.days = json.list("days", Day::new);
  }

  /** The first day, e.g. 2026-12-01. */
  public String getFrom() {
    return from;
  }

  /** The last day. */
  public String getTo() {
    return to;
  }

  public String getTag() {
    return tag;
  }

  public Numbers getTotals() {
    return totals;
  }

  /** Every day of the range, oldest first, when grouped by day. Empty otherwise. */
  public List<Day> getDays() {
    return days;
  }

  /** The counts of a range or a day. */
  public static class Numbers {
    private final int sent;
    private final int delivered;
    private final int bounced;
    private final int complained;
    private final Engagement opened;
    private final Engagement clicked;
    private final Rates rates;

    Numbers(JsonObject json) {
      this.sent = json.integer("sent");
      this.delivered = json.integer("delivered");
      this.bounced = json.integer("bounced");
      this.complained = json.integer("complained");
      this.opened = json.object("opened", Engagement::new);
      this.clicked = json.object("clicked", Engagement::new);
      this.rates = json.object("rates", Rates::new);
    }

    /** Recipients Amazon SES accepted. */
    public int getSent() {
      return sent;
    }

    public int getDelivered() {
      return delivered;
    }

    /** Hard bounces. */
    public int getBounced() {
      return bounced;
    }

    public int getComplained() {
      return complained;
    }

    public Engagement getOpened() {
      return opened;
    }

    public Engagement getClicked() {
      return clicked;
    }

    public Rates getRates() {
      return rates;
    }
  }

  /** Opens or clicks in a range. */
  public static final class Engagement {
    private final int unique;
    private final int total;
    private final int machine;
    private final int uniqueHuman;

    Engagement(JsonObject json) {
      this.unique = json.integer("unique");
      this.total = json.integer("total");
      this.machine = json.integer("machine");
      this.uniqueHuman = json.integer("unique_human");
    }

    /** Emails opened (or clicked) for the first time in the range. */
    public int getUnique() {
      return unique;
    }

    /** Every open (or click), repeats included. */
    public int getTotal() {
      return total;
    }

    /** The part of the total that looks automatic. */
    public int getMachine() {
      return machine;
    }

    /** Emails with a first open (or click) that does not look automatic. */
    public int getUniqueHuman() {
      return uniqueHuman;
    }
  }

  /** Rates from 0 to 1, or null when there is nothing to divide by. */
  public static final class Rates {
    private final Double delivery;
    private final Double bounce;
    private final Double complaint;
    private final Double open;
    private final Double click;
    private final Double openHuman;
    private final Double clickHuman;

    Rates(JsonObject json) {
      this.delivery = json.doubleOrNull("delivery");
      this.bounce = json.doubleOrNull("bounce");
      this.complaint = json.doubleOrNull("complaint");
      this.open = json.doubleOrNull("open");
      this.click = json.doubleOrNull("click");
      this.openHuman = json.doubleOrNull("open_human");
      this.clickHuman = json.doubleOrNull("click_human");
    }

    public Double getDelivery() {
      return delivery;
    }

    public Double getBounce() {
      return bounce;
    }

    public Double getComplaint() {
      return complaint;
    }

    public Double getOpen() {
      return open;
    }

    public Double getClick() {
      return click;
    }

    public Double getOpenHuman() {
      return openHuman;
    }

    public Double getClickHuman() {
      return clickHuman;
    }
  }

  /** The numbers of one day. */
  public static final class Day extends Numbers {
    private final String day;

    Day(JsonObject json) {
      super(json);
      this.day = json.string("day");
    }

    /** The day, e.g. 2026-12-01. */
    public String getDay() {
      return day;
    }
  }
}
