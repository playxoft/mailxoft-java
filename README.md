# Mailxoft Java SDK

[![Test](https://github.com/playxoft/mailxoft-java/actions/workflows/test.yml/badge.svg)](https://github.com/playxoft/mailxoft-java/actions/workflows/test.yml)
[![JitPack](https://jitpack.io/v/playxoft/mailxoft-java.svg)](https://jitpack.io/#playxoft/mailxoft-java)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

The official Java client for the [Mailxoft](https://mail.playxoft.com) email API. Java 11 or newer, no runtime dependencies.

## Install

### Today: JitPack

Until the package is on Maven Central, install it from [JitPack](https://jitpack.io/#playxoft/mailxoft-java).

**Maven**

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.playxoft</groupId>
  <artifactId>mailxoft-java</artifactId>
  <version>v0.1.0</version>
</dependency>
```

**Gradle**

```kotlin
repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.github.playxoft:mailxoft-java:v0.1.0")
}
```

### Maven Central

Not published yet. Use JitPack until it is.

## Quick start

Create an API key in the Mailxoft dashboard (**API keys**) and put it in your environment as `MAILXOFT_API_KEY`.

```java
Mailxoft mailxoft = new Mailxoft(); // reads MAILXOFT_API_KEY

SendEmailResponse sent = mailxoft.emails().send(SendEmailOptions.builder()
    .from("Acme <hello@example.com>")
    .to("you@example.com")
    .subject("Hello")
    .html("<p>It works.</p>")
    .build());
```

Everything is in `com.playxoft.mailxoft`. A test key (`mx_test_...`) runs every check but never sends, and works before your domain is verified. The answer then lists what a live key would refuse in `sent.getWarnings()`.

## Examples

### Send with a template

```java
mailxoft.emails().send(SendEmailOptions.builder()
    .from("Acme <hello@example.com>")
    .to("you@example.com")
    .template("welcome")
    .variable("first_name", "Ada")
    .attachment(Attachment.of("invoice.pdf", pdfBytes, "application/pdf"))
    .build(), RequestOptions.idempotencyKey("welcome-user-123"));
```

Every send carries an `Idempotency-Key`, so the SDK's own retries never send twice. Pass your own key (an order ID, a user ID) so your code running twice does not send twice either.

### Domains

```java
Domain domain = mailxoft.domains().create("example.com");
for (Domain.Record record : domain.getRecords()) {
    System.out.println(record.getType() + " " + record.getName() + " " + record.getValue()); // add at your DNS host
}
domain = mailxoft.domains().verify(domain.getId());
```

### Templates with data

```java
Template template = mailxoft.templates().create(CreateTemplateOptions.builder()
    .name("Welcome")
    .subject("Welcome, {{first_name}}")
    .html("<p>Hi {{first_name}}, thanks for joining Acme.</p>")
    .build());
RenderedTemplate preview = mailxoft.templates().render(template.getSlug(),
    RenderTemplateOptions.builder().variable("first_name", "Ada").build());
```

### Contacts and broadcasts

```java
Audience audience = mailxoft.audiences().create("Newsletter");
mailxoft.contacts().bulk(BulkContactsOptions.builder()
    .contact(ContactInput.builder().email("you@example.com").firstName("Ada").build())
    .audienceId(audience.getId())
    .build());
Broadcast draft = mailxoft.broadcasts().create(CreateBroadcastOptions.builder()
    .name("December news")
    .from("Acme <news@example.com>")
    .subject("December at Acme")
    .html("<p>Hi {{first_name}}, ...</p>")
    .audienceId(audience.getId())
    .build());
mailxoft.broadcasts().schedule(draft.getId(), Instant.parse("2026-12-24T09:00:00Z"));
```

Every list has `list` (one page) and `listAll`, which fetches pages as the loop goes:

```java
for (Contact contact : mailxoft.contacts().listAll(ListContactsOptions.builder()
        .audienceId(audience.getId()).status("subscribed").build())) {
    System.out.println(contact.getEmail());
}
```

On update builders, passing `null` to a field the API lets you clear sends `null` and clears it, e.g. `UpdateInboundAddressOptions.builder().forwardTo(null)`.

### Inbound email

```java
mailxoft.inbound().addresses().create(CreateInboundAddressOptions.builder()
    .address("support@inbound.example.com")
    .build());
Page<InboundEmailSummary> unread = mailxoft.inbound().emails().list(ListInboundEmailsOptions.builder().unread(true).build());
InboundEmail email = mailxoft.inbound().emails().get(unread.getData().get(0).getId()); // body and download links
mailxoft.inbound().emails().markRead(email.getId());
```

### Webhooks

Create an endpoint once and store its secret (it is shown only once):

```java
CreatedWebhookEndpoint endpoint = mailxoft.webhooks().create(CreateWebhookOptions.builder()
    .url("https://example.com/webhooks/mailxoft")
    .events(WebhookEvent.EMAIL_BOUNCED, WebhookEvent.EMAIL_RECEIVED)
    .build());
// save endpoint.getSecret()
```

Then check every request against the raw body, read as bytes. No API key is needed for this:

```java
byte[] rawBody = request.getInputStream().readAllBytes();
try {
    WebhookEvent event = WebhookVerifier.verify(rawBody, request.getHeader("Mailxoft-Signature"), secret);
    switch (event.getType()) {
        case WebhookEvent.EMAIL_BOUNCED:
            System.out.println("bounced: " + event.getEmailData().getTo());
            break;
        case WebhookEvent.EMAIL_RECEIVED:
            System.out.println("received: " + event.getReceivedData().getSubject());
            break;
    }
    response.setStatus(204);
} catch (MailxoftWebhookException e) {
    response.setStatus(400);
}
```

Use the `byte[]` overloads. A servlet's `getReader()` decodes the body as ISO-8859-1 unless told otherwise, which breaks the signature on non-ASCII text. `event.getId()` stays the same on retries, so use it to drop duplicates.

## Errors

Every failed call throws a `MailxoftException` (unchecked) with the HTTP status, a stable code, the message, a docs link and the request ID:

```java
try {
    mailxoft.emails().send(email);
} catch (MailxoftException e) {
    switch (e.getCode()) {
        case ErrorCode.DOMAIN_NOT_VERIFIED:
            // verify the domain first
            break;
        case ErrorCode.RATE_LIMITED:
            // wait e.getRetryAfter()
            break;
        default:
            System.err.println(e.getCode() + " " + e.getMessage() + " " + e.getRequestId());
    }
}
```

The SDK adds three codes of its own: `network_error` and `timeout` (status 0), and `unexpected_response` for an answer that is not the API's JSON.

## Configuration

```java
Mailxoft mailxoft = Mailxoft.builder()
    .apiKey("mx_live_...")                  // default: MAILXOFT_API_KEY
    .baseUrl("https://mail.example.com")    // a self-hosted instance
    .timeout(Duration.ofSeconds(10))        // per attempt, default 30 s
    .maxRetries(3)                          // default 2
    .build();
```

| Setting | Default |
|---|---|
| API key | `MAILXOFT_API_KEY` |
| Base URL | `MAILXOFT_API_URL`, else `https://mail.playxoft.com` (`Mailxoft.DEFAULT_BASE_URL`) |
| Timeout | 30 seconds per attempt |
| Retries | 2, after a 429, a 5xx, a network error or a timeout, with backoff and `Retry-After` |

The base URL must use `https`. Plain `http://` is only allowed for `localhost`, `127.0.0.1` and `[::1]`, so a typo never sends your key in cleartext. Redirects are never followed: a redirect answer fails with `unexpected_response`, and a custom `HttpClient` must keep `HttpClient.Redirect.NEVER` (the default).

The constructor throws `IllegalArgumentException` with a clear message when the key is missing or does not look like a Mailxoft key, or the base URL is not allowed. Neither the key nor the URL is ever printed. Create one client and share it: it is safe to use from many threads.

## Docs

Full docs and the API reference: [mail.playxoft.com/docs](https://mail.playxoft.com/docs).

## Development

```bash
scripts/test.sh   # plain javac and java, no Maven needed
mvn verify        # the same tests through JUnit, plus the source and javadoc jars
```

Releases: tag a version (`git tag v0.1.0 && git push origin v0.1.0`). JitPack builds the tag on first use. The release workflow publishes to Maven Central only once the repository has its secrets.

## License

[MIT](LICENSE)
