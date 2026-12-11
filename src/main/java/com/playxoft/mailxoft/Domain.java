package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;

/** A sending domain with the DNS records to add. */
public final class Domain extends DomainSummary {
  private final String mailFromDomain;
  private final Dmarc dmarc;
  private final Ses ses;
  private final List<Record> records;

  Domain(JsonObject json) {
    super(json);
    this.mailFromDomain = json.string("mail_from_domain");
    this.dmarc = json.object("dmarc", Dmarc::new);
    this.ses = json.object("ses", Ses::new);
    this.records = json.list("records", Record::new);
  }

  public String getMailFromDomain() {
    return mailFromDomain;
  }

  public Dmarc getDmarc() {
    return dmarc;
  }

  public Ses getSes() {
    return ses;
  }

  public List<Record> getRecords() {
    return records;
  }

  /** What was found about the domain's DMARC record. */
  public static final class Dmarc {
    private final boolean found;
    private final String record;
    private final String parent;

    Dmarc(JsonObject json) {
      this.found = json.bool("found");
      this.record = json.string("record");
      this.parent = json.string("parent");
    }

    public boolean isFound() {
      return found;
    }

    public String getRecord() {
      return record;
    }

    public String getParent() {
      return parent;
    }
  }

  /** The domain's status in Amazon SES. */
  public static final class Ses {
    private final String identityStatus;
    private final String dkimStatus;
    private final String mailFromStatus;

    Ses(JsonObject json) {
      this.identityStatus = json.string("identity_status");
      this.dkimStatus = json.string("dkim_status");
      this.mailFromStatus = json.string("mail_from_status");
    }

    public String getIdentityStatus() {
      return identityStatus;
    }

    public String getDkimStatus() {
      return dkimStatus;
    }

    public String getMailFromStatus() {
      return mailFromStatus;
    }
  }

  /** One DNS record to add. */
  public static final class Record {
    private final String purpose;
    private final String type;
    private final String name;
    private final String value;
    private final Integer priority;
    private final boolean required;
    private final String status;
    private final Instant lastCheckedAt;

    Record(JsonObject json) {
      this.purpose = json.string("purpose");
      this.type = json.string("type");
      this.name = json.string("name");
      this.value = json.string("value");
      this.priority = json.integerOrNull("priority");
      this.required = json.bool("required");
      this.status = json.string("status");
      this.lastCheckedAt = json.instant("last_checked_at");
    }

    /** {@code dkim}, {@code mail_from_mx}, {@code mail_from_spf} or {@code dmarc}. */
    public String getPurpose() {
      return purpose;
    }

    /** {@code CNAME}, {@code MX} or {@code TXT}. */
    public String getType() {
      return type;
    }

    /** The full name, e.g. abc123._domainkey.example.com. */
    public String getName() {
      return name;
    }

    public String getValue() {
      return value;
    }

    /** Set for MX records only. */
    public Integer getPriority() {
      return priority;
    }

    /** False for DMARC: recommended, not needed to send. */
    public boolean isRequired() {
      return required;
    }

    /** {@code pending}, {@code found}, {@code missing}, {@code mismatch} or {@code covered}. */
    public String getStatus() {
      return status;
    }

    public Instant getLastCheckedAt() {
      return lastCheckedAt;
    }
  }
}
