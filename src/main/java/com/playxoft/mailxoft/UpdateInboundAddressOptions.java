package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** Changes to an inbound address. */
public final class UpdateInboundAddressOptions {
  final Map<String, Object> body;

  private UpdateInboundAddressOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link UpdateInboundAddressOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** Null clears it. */
    public Builder description(String description) {
      Fields.putNullable(body, "description", description);
      return this;
    }

    /** Null turns forwarding off. */
    public Builder forwardTo(String forwardTo) {
      Fields.putNullable(body, "forward_to", forwardTo);
      return this;
    }

    public Builder enabled(boolean enabled) {
      Fields.put(body, "enabled", enabled);
      return this;
    }

    /** The options. */
    public UpdateInboundAddressOptions build() {
      return new UpdateInboundAddressOptions(body);
    }
  }
}
