package com.playxoft.mailxoft;

/** Receiving email: addresses and the emails they got. Needs a full access key. */
public final class Inbound {
  private final InboundAddresses addresses;
  private final InboundEmails emails;

  Inbound(Transport http) {
    this.addresses = new InboundAddresses(http);
    this.emails = new InboundEmails(http);
  }

  /** Inbound addresses ({@code /v1/inbound/addresses}). */
  public InboundAddresses addresses() {
    return addresses;
  }

  /** Received emails ({@code /v1/inbound/emails}). */
  public InboundEmails emails() {
    return emails;
  }
}
