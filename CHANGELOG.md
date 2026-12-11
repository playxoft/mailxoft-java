# Changelog

All notable changes to the Mailxoft Java SDK. Versions follow [semantic versioning](https://semver.org).

## 0.1.0

The first public release.

- `new Mailxoft()` reads the API key from `MAILXOFT_API_KEY` and the base URL from `MAILXOFT_API_URL`, else uses the hosted Mailxoft at `https://mail.playxoft.com`. `new Mailxoft(apiKey)` and `Mailxoft.builder()` take settings directly.
- Every operation of the API: emails (send, batch, list, get, reschedule, cancel, opens and clicks), analytics, OTP codes, magic links, address validation, domains, templates, audiences, contacts, broadcasts, webhook endpoints, suppressions and inbound email.
- Builders for every request (`SendEmailOptions.builder()...build()`) and typed answers with getters.
- `WebhookVerifier.verify` checks the `Mailxoft-Signature` header and returns the typed event.
- Failed calls throw `MailxoftException` with the status, code, message, docs link, details, request ID and `Retry-After`.
- Retries with backoff for 429, 5xx, network errors and timeouts, and an idempotency key on every send so retries never send twice.
- `list` and `listAll` for every list, with cursor pagination.
- The base URL must use https; plain http is only allowed for localhost, 127.0.0.1 and [::1]. Redirects are never followed.
- No runtime dependencies: Java 11 or newer, `java.net.http.HttpClient` and a small built-in JSON reader and writer.
