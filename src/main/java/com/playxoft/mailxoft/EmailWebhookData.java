package com.playxoft.mailxoft;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** The data of the email.* events about sent emails. */
public final class EmailWebhookData {
  private final String emailId;
  private final String from;
  private final List<String> to;
  private final String subject;
  private final Map<String, String> tags;
  private final List<String> recipients;
  private final Bounce bounce;
  private final Complaint complaint;
  private final String smtpResponse;
  private final Open open;
  private final Click click;
  private final EmailTracking tracking;
  private final boolean test;

  EmailWebhookData(JsonObject json) {
    this.emailId = json.string("email_id");
    this.from = json.string("from");
    this.to = json.strings("to");
    this.subject = json.string("subject");
    this.tags = json.stringMap("tags");
    this.recipients = json.strings("recipients");
    this.bounce = json.object("bounce", Bounce::new);
    this.complaint = json.object("complaint", Complaint::new);
    this.smtpResponse = json.string("smtp_response");
    this.open = json.object("open", Open::new);
    this.click = json.object("click", Click::new);
    this.tracking = json.object("tracking", EmailTracking::new);
    this.test = json.bool("test");
  }

  public String getEmailId() {
    return emailId;
  }

  public String getFrom() {
    return from;
  }

  public List<String> getTo() {
    return to;
  }

  public String getSubject() {
    return subject;
  }

  public Map<String, String> getTags() {
    return tags;
  }

  /** The addresses the event is about, when SES says which. */
  public List<String> getRecipients() {
    return recipients;
  }

  /** Set for email.bounced. */
  public Bounce getBounce() {
    return bounce;
  }

  /** Set for email.complained. */
  public Complaint getComplaint() {
    return complaint;
  }

  /** Set for email.delivered. */
  public String getSmtpResponse() {
    return smtpResponse;
  }

  /** Set for email.opened. */
  public Open getOpen() {
    return open;
  }

  /** Set for email.clicked. */
  public Click getClick() {
    return click;
  }

  /** The email's running totals, this event included (email.opened and email.clicked). */
  public EmailTracking getTracking() {
    return tracking;
  }

  /** True for events sent with the dashboard's "Send test" button. */
  public boolean isTest() {
    return test;
  }

  /** A bounce. A hard bounce puts the address on the suppression list. */
  public static final class Bounce {
    private final String type;
    private final String subType;
    private final String message;

    Bounce(JsonObject json) {
      this.type = json.string("type");
      this.subType = json.string("sub_type");
      this.message = json.string("message");
    }

    /** {@code hard} or {@code soft}. */
    public String getType() {
      return type;
    }

    public String getSubType() {
      return subType;
    }

    public String getMessage() {
      return message;
    }
  }

  /** A spam complaint. */
  public static final class Complaint {
    private final String feedbackType;

    Complaint(JsonObject json) {
      this.feedbackType = json.string("feedback_type");
    }

    public String getFeedbackType() {
      return feedbackType;
    }
  }

  /** An open: when, the app, and whether it looks automatic. */
  public static final class Open {
    private final Instant at;
    private final String userAgent;
    private final boolean machine;

    Open(JsonObject json) {
      this.at = json.instant("at");
      this.userAgent = json.string("user_agent");
      this.machine = json.bool("machine");
    }

    public Instant getAt() {
      return at;
    }

    public String getUserAgent() {
      return userAgent;
    }

    public boolean isMachine() {
      return machine;
    }
  }

  /** A link click. */
  public static final class Click {
    private final Instant at;
    private final String link;
    private final String userAgent;
    private final boolean machine;

    Click(JsonObject json) {
      this.at = json.instant("at");
      this.link = json.string("link");
      this.userAgent = json.string("user_agent");
      this.machine = json.bool("machine");
    }

    public Instant getAt() {
      return at;
    }

    public String getLink() {
      return link;
    }

    public String getUserAgent() {
      return userAgent;
    }

    public boolean isMachine() {
      return machine;
    }
  }
}
