package com.playxoft.mailxoft;

import java.util.List;

/** The DNS records added to the domain's Cloudflare zone. */
public final class AutoDnsResult {
  private final List<DnsRecord> created;
  private final List<DnsRecord> skipped;
  private final Domain domain;

  AutoDnsResult(JsonObject json) {
    this.created = json.list("created", DnsRecord::new);
    this.skipped = json.list("skipped", DnsRecord::new);
    this.domain = json.object("domain", Domain::new);
  }

  public List<DnsRecord> getCreated() {
    return created;
  }

  public List<DnsRecord> getSkipped() {
    return skipped;
  }

  public Domain getDomain() {
    return domain;
  }

  /** A DNS record that was added or skipped. */
  public static final class DnsRecord {
    private final String type;
    private final String name;
    private final String reason;

    DnsRecord(JsonObject json) {
      this.type = json.string("type");
      this.name = json.string("name");
      this.reason = json.string("reason");
    }

    public String getType() {
      return type;
    }

    public String getName() {
      return name;
    }

    /** Why it was skipped: {@code exists}, {@code conflict} or {@code covered}. Null for created records. */
    public String getReason() {
      return reason;
    }
  }
}
