package com.playxoft.mailxoft;

import java.util.LinkedHashMap;
import java.util.Map;

/** An inbound address to add. */
public final class CreateInboundAddressOptions {
  final Map<String, Object> body;

  private CreateInboundAddressOptions(Map<String, Object> body) {
    this.body = Fields.copy(body);
  }

  /** A new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builds a {@link CreateInboundAddressOptions}. */
  public static final class Builder {
    private final Map<String, Object> body = new LinkedHashMap<>();

    private Builder() {}

    /** e.g. support@inbound.example.com, or *@inbound.example.com for every address. */
    public Builder address(String address) {
      Fields.put(body, "address", address);
      return this;
    }

    public Builder description(String description) {
      Fields.put(body, "description", description);
      return this;
    }

    /** Forwards each email there, once its owner confirms. */
    public Builder forwardTo(String forwardTo) {
      Fields.put(body, "forward_to", forwardTo);
      return this;
    }

    public Builder enabled(boolean enabled) {
      Fields.put(body, "enabled", enabled);
      return this;
    }

    /** The options. */
    public CreateInboundAddressOptions build() {
      return new CreateInboundAddressOptions(body);
    }
  }
}
