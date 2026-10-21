# Phase 5 — HTTP Transport, Configuration and Base Client: Design Spec

**Date:** 2026-10-21
**Status:** Approved 2026-10-21
**Scope:** ERP-channel HTTP transport, immutable configuration, authentication headers and a public low-level base client. No endpoint methods, response-document parsing or API error mapping.

---

## 1. Summary

Phase 5 adds the HTTP layer that Phase 6 endpoint methods will call. It provides:

- an immutable `MydataConfig` with environment, credentials and timeouts;
- a public `MydataClient` that sends an authenticated `MydataRequest`;
- a public, immutable `MydataResponse` carrying the status, headers and body;
- typed transport exceptions for connection, timeout and interruption failures;
- a small package-private transport that wraps `java.net.http.HttpClient`.

The client targets the AADE ERP channel only. The base URI is configurable, so a
later Provider-channel implementation can reuse the transport without changing
the public API.

---

## 2. Goals

- Send GET and POST requests to the AADE ERP API with `aade-user-id` and
  `ocp-apim-subscription-key` authentication.
- Support relative paths, multi-value query parameters and raw XML request
  bodies.
- Return every HTTP response, including 3xx, 4xx and 5xx, without throwing.
- Distinguish connection, timeout and interruption failures with typed exceptions.
- Be immutable and thread-safe, with explicit `HttpClient` ownership.
- Remain zero-runtime-dependency and testable without live AADE calls.
- Keep secrets out of `toString()`, exception messages and logs.
- Behave as a reusable library for other Java applications: no global state,
  no application policy and no coupling to a framework.

## 3. Non-goals (deferred)

- Endpoint methods such as `sendInvoices`, `requestDocs` or `cancelInvoice`
  (Phase 6).
- Parsing responses into `ResponseDoc`, `RequestedDoc` or sealed result types
  (Phase 6).
- Mapping 4xx/5xx bodies to API exceptions (Phase 6).
- The Provider channel (`/myDataProvider/`), provider-specific endpoints and
  provider credentials.
- Automatic retries, rate-limit handling or backoff.
- Asynchronous public API, streaming bodies, reactive types or virtual-thread
  executors.
- Logging, metrics, tracing or telemetry.
- Environment variables, system properties or framework integration.
- OAuth or token refresh. AADE uses API-key headers, not OAuth.
- Custom TLS configuration helpers or proxy configuration helpers; callers can
  inject a configured `HttpClient`.
- Automatic XSD validation of request or response bodies.
- Per-request timeout overrides.
- A JPMS `module-info.java`. Phase 5 keeps the library free of split packages
  and global state; the module descriptor is a Phase 7 release decision.

## 4. Constraints

| Constraint | Value |
|---|---|
| Java | 25 (LTS) |
| Runtime dependencies | none (JDK only) |
| Test dependency | JUnit Jupiter 6.1.3 |
| HTTP client | `java.net.http.HttpClient` |
| Package | `io.github.marinosagap.aade.mydata.http` |
| Channel | AADE ERP only |
| Test environment base URI | `https://mydataapidev.aade.gr/` |
| Production base URI | `https://mydatapi.aade.gr/myDATA/` |
| Default connect timeout | 10 seconds |
| Default request timeout | 60 seconds |
| Request content type | `text/xml; charset=UTF-8` |
| Authentication headers | `aade-user-id`, `ocp-apim-subscription-key` |
| Encoding | UTF-8 for query values and XML bodies |

---

## 5. Public API

Package: `io.github.marinosagap.aade.mydata.http`

```java
public enum MydataEnvironment {
    TEST,
    PRODUCTION;

    public URI baseUri();
}

public record MydataCredentials(String userId, String subscriptionKey) {
    // canonical constructor validates both values
    // toString() redacts subscriptionKey
}

public record MydataConfig(
        MydataEnvironment environment,
        MydataCredentials credentials,
        URI baseUri,
        Duration connectTimeout,
        Duration requestTimeout) {

    public static Builder builder();

    public static final class Builder {
        public Builder environment(MydataEnvironment environment);
        public Builder credentials(MydataCredentials credentials);
        public Builder credentials(String userId, String subscriptionKey);
        public Builder baseUri(URI baseUri);
        public Builder connectTimeout(Duration connectTimeout);
        public Builder requestTimeout(Duration requestTimeout);
        public MydataConfig build();
    }
}

public enum HttpMethod {
    GET,
    POST
}

public record MydataRequest(
        HttpMethod method,
        String path,
        Map<String, List<String>> query,
        Map<String, String> headers,
        byte[] body) {

    public static MydataRequest get(String path);
    public static MydataRequest post(String path, byte[] body);

    public MydataRequest withQuery(String name, String value);
    public MydataRequest withQuery(String name, List<String> values);
    public MydataRequest withHeader(String name, String value);
}

public record MydataResponse(
        int statusCode,
        Map<String, List<String>> headers,
        byte[] body) {

    public boolean isSuccessful();
    public Optional<String> firstHeader(String name);
    public String bodyAsUtf8();
}

public final class MydataClient implements AutoCloseable {

    public static MydataClient create(MydataConfig config);
    public static MydataClient create(MydataConfig config, HttpClient httpClient);

    public MydataConfig config();
    public MydataResponse send(MydataRequest request);

    @Override
    public void close();
}
```

All public types and members have complete Javadoc. A `package-info.java` gives the
package overview and a usage example.

### 5.1 Exceptions

```text
MydataTransportException extends RuntimeException
├── MydataConnectionException
├── MydataTimeoutException
└── MydataInterruptedException
```

- `MydataConnectionException` — DNS, TCP, TLS, read or write failure before a
  complete HTTP response is available.
- `MydataTimeoutException` — connect or response timeout.
- `MydataInterruptedException` — the calling thread was interrupted while
  waiting; the interrupt flag is restored before the exception is thrown.
- All are unchecked. Invalid configuration or requests use
  `IllegalArgumentException` or `NullPointerException`; sending after `close()`
  uses `IllegalStateException`.

---

## 6. Configuration

### 6.1 Environment

`MydataEnvironment` is required. It has no default, so a caller cannot
accidentally send production traffic by omitting a field.

| Value | Base URI |
|---|---|
| `TEST` | `https://mydataapidev.aade.gr/` |
| `PRODUCTION` | `https://mydatapi.aade.gr/myDATA/` |

### 6.2 Credentials

- `userId` and `subscriptionKey` are required, non-blank and must contain
  printable ASCII only (`U+0020`–`U+007E`). This rejects carriage return, line
  feed, other control characters, non-ASCII text and the characters that
  `java.net.http.HttpRequest.Builder.header` refuses. Validation happens at
  construction, so a rejected credential never reaches the transport.
- Credentials are stored as strings. There is no `Secret` wrapper.
- `MydataCredentials.toString()` prints the user id and `subscriptionKey=***`.
  It never prints the key.
- `MydataConfig.toString()` is safe because it delegates to the redacted
  credentials representation.

### 6.3 Base URI override

`Builder.baseUri(URI)` is optional. When absent, the environment's URI is used.
When present, it must:

- be absolute;
- use `http` or `https`;
- have no user-info, query or fragment;
- have a non-null host.

The URI is normalised to end with `/`. `http` is allowed for loopback mock
servers and gateways; production callers should use `https`.

### 6.4 Timeouts

- `connectTimeout` defaults to 10 seconds and applies only to the `HttpClient`
  the library creates. It cannot change an injected client.
- `requestTimeout` defaults to 60 seconds and is applied to every request via
  `HttpRequest.Builder.timeout(Duration)`.
- Both must be strictly positive.

### 6.5 Immutability

`MydataConfig` is a record. The canonical constructor validates every component,
including a direct call that bypasses the builder. The builder holds mutable
state only until `build()` returns.

---

## 7. Authentication and headers

The client always adds:

| Header | Value |
|---|---|
| `aade-user-id` | `credentials.userId()` |
| `ocp-apim-subscription-key` | `credentials.subscriptionKey()` |
| `accept` | `text/xml` |
| `user-agent` | `aade-mydata-java` |
| `content-type` | `text/xml; charset=UTF-8`, only when the body is non-empty |

Header names are case-insensitive on the wire and are normalised to lowercase
inside the library. Credential and custom header values must contain printable
ASCII only (`U+0020`-`U+007E`). The restriction is validated when the
configuration or request is built, so a value the JDK would reject never
reaches the transport and cannot appear in a JDK exception message.

`MydataRequest.withHeader(name, value)` supports additional headers. The
following names are reserved and rejected with `IllegalArgumentException`:

- `aade-user-id`
- `ocp-apim-subscription-key`
- `accept`
- `content-type`
- `user-agent`
- `host`
- `content-length`
- `connection`
- `expect`
- `upgrade`
- `transfer-encoding`

The last six are also restricted by `java.net.http.HttpClient`; rejecting them
early gives a clearer error.

---

## 8. Request model

### 8.1 Path

`path` is a relative path below the configured base URI. It must:

- be non-blank;
- not start with `/`;
- not contain a scheme, authority, query or fragment;
- not contain `.` or `..` segments;
- consist only of ASCII letters, digits, `.`, `_`, `~`, `-` and `/` between
  non-empty segments.

Examples: `SendInvoices`, `RequestDocs`, `RequestVatInfo`.

The final URI is the base URI followed by the path. The request cannot escape
the base URI and cannot redirect credentials to another origin.

### 8.2 Query parameters

`query` is a map of names to immutable value lists. Names must be non-blank;
values must be non-null; lists must be non-empty. Insertion order is preserved.

Values are encoded as UTF-8 with `URLEncoder`. For example,
`dateFrom=01/01/2026` becomes `dateFrom=01%2F01%2F2026`.

`withQuery` appends values to an existing name. `withQuery(name, List)` appends
all values in list order.

### 8.3 Body

- `GET` must have an empty body.
- `POST` may have an empty body for query-only endpoints such as
  `CancelInvoice`.
- Bodies are raw bytes. `MydataXml.toBytes(...)` is the intended producer.
- `body()` returns a defensive copy. The canonical constructor copies the input.

### 8.4 Defensive copies and equality

`MydataRequest` and `MydataResponse` copy their maps, lists and byte arrays in
the canonical constructor. Their accessors return immutable collections and a
cloned body. They override `equals`, `hashCode` and `toString` so arrays compare
by content and `toString` prints only the body length, never the body.

---

## 9. Response model

- `statusCode` is the HTTP status code and must be in the range 100–599.
- `headers` is an immutable map with lowercase names and immutable value lists.
  Repeated headers are merged into one list.
- `firstHeader(name)` matches case-insensitively and returns the first value.
- `body()` returns a defensive copy.
- `bodyAsUtf8()` decodes the body as UTF-8.
- `isSuccessful()` is true for 200–299.
- `toString()` prints the status, header count and body length, not the body.

Every HTTP status is returned. The transport does not throw for 3xx, 4xx or 5xx.
Phase 6 will interpret status codes and parse error documents.

---

## 10. Client lifecycle

### 10.1 Default client

`MydataClient.create(config)` builds an `HttpClient` with:

- the configured connect timeout;
- `HttpClient.Redirect.NEVER`;
- the JDK default executor, proxy selector, SSL context and HTTP version.

The client owns this `HttpClient` and closes it on `close()`.

### 10.2 Injected client

`MydataClient.create(config, httpClient)` borrows the supplied client. Closing
the `MydataClient` does not close it. The config's connect timeout is not applied
to an injected client; the caller is responsible for its connect timeout,
redirect policy, proxy and TLS configuration.

The library still sets the per-request timeout.

### 10.3 Thread safety and close

- `MydataClient` is immutable apart from an atomic closed flag.
- Concurrent `send` calls are allowed.
- `close()` is idempotent.
- `send` after `close()` throws `IllegalStateException`.
- `close()` on a client with an injected `HttpClient` marks the wrapper closed
  but leaves the injected client usable.
- No logging is performed.

---

## 11. Error handling

| Condition | Result |
|---|---|
| Invalid config or request | `IllegalArgumentException` / `NullPointerException` at construction |
| DNS, TCP, TLS or I/O failure | `MydataConnectionException` |
| Connect or request timeout | `MydataTimeoutException` |
| Thread interrupted while sending | `MydataInterruptedException`; interrupt flag restored |
| Send after close | `IllegalStateException` |
| Any HTTP status, including 401, 403, 429 and 5xx | `MydataResponse` returned normally |
| Redirect | Not followed; 3xx returned |

Exception messages may include the HTTP method and target URI. They never include
credentials, request headers or request/response bodies.

The library adds no retry policy. `SendInvoices` is not idempotent, so automatic
retries could double-submit invoices.

---

## 12. Security

- Credentials are sent only to the configured base URI. Path validation prevents
  escaping the base path or supplying an absolute URI.
- The default client does not follow redirects, so authentication headers cannot
  be forwarded by a 3xx response.
- The caller must configure an injected `HttpClient` not to follow redirects if
  that behaviour matters to them.
- Credential and extra-header values are limited to printable ASCII, which
  rejects CR/LF, other controls and non-ASCII text before the transport, and
  prevents header injection.
- Reserved headers cannot override authentication or content metadata.
- No secrets or bodies appear in `toString()` or transport exception messages.
- No logging of headers, credentials or payloads.

---

## 13. Library and module contract

This project is a reusable SDK consumed by other Java applications. Phase 5
therefore follows these rules:

- **No global state.** There is no static client, credential store, cache or
  configuration singleton. Two applications, or two tenants of one application,
  can use different credentials, base URIs and timeouts in the same JVM.
- **Explicit ownership.** The caller owns the `MydataClient` and, when injected,
  the `HttpClient`. The library closes only the client it created.
- **Small public surface.** `MydataClient`, `MydataConfig`,
  `MydataCredentials`, `MydataEnvironment`, `MydataRequest`, `MydataResponse`,
  `HttpMethod` and the transport exceptions are public. `HttpTransport`,
  `RequestUri` and `RequestHeaders` are package-private.
- **No application policy.** The library does not read environment variables or
  system properties, does not log, does not write to stdout or stderr and never
  calls `System.exit`.
- **Thread safety.** Immutable configuration and request/response values plus a
  thread-safe client let a host application share one client across threads.
- **Framework neutrality.** No Spring, CDI, Jakarta, logging facade or JSON
  dependency. The host application wires the client.
- **Module-path friendliness.** Packages remain unsplit and the public packages
  do not depend on test or implementation packages. A `module-info.java` is
  deferred to the release phase.
- **Stable signatures.** Phase 6 will add endpoint methods around this API
  rather than replace it.

## 14. Testing

Unit tests cover:

- environment base URIs;
- credential validation and redaction;
- config defaults, required fields, base-URI normalisation and timeout
  validation;
- request factories, path validation, query accumulation, header validation and
  defensive copies;
- response status helpers, case-insensitive headers and defensive copies;
- URI construction and query encoding;
- default, authentication and custom headers;
- exception hierarchy, messages and causes.

Loopback integration tests use `com.sun.net.httpserver.HttpServer` bound to
`127.0.0.1` with an ephemeral port. They cover:

- method, path, raw query, headers and body bytes received by the server;
- every HTTP status returned without throwing;
- redirects not followed;
- request timeout;
- connection refused;
- interruption and interrupt-flag restoration;
- default-client close semantics;
- injected-client ownership;
- two independent clients with different credentials and base URIs in one JVM;
- no automatic retry of a 5xx response.

No test contacts AADE or any non-loopback host.

---

## 15. Documentation

- Full Javadoc for every public type and member.
- `package-info.java` with a usage example.
- README HTTP section and roadmap update.
- CHANGELOG entry under `[Unreleased]`.
- No changes to `docs/coverage.md`; Phase 5 does not add XSD types.

---

## 16. Future phases

Phase 6 will use `MydataClient.send` to add endpoint methods, build requests from
the model layer, parse `ResponseDoc`/`RequestedDoc` documents and map HTTP/API
errors to sealed result types or domain exceptions. The transport API is designed
to stay unchanged when that happens.

The Provider channel can later add its own base URI and endpoint layer without
changing `MydataRequest`, `MydataResponse` or `MydataClient.send`.
