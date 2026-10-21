# Phase 5 — HTTP Transport, Configuration and Base Client Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the reusable ERP-channel HTTP layer: immutable configuration and credentials, a public low-level `MydataClient`, authenticated requests, immutable responses and typed transport failures.

**Architecture:** A small public API in `io.github.marinosagap.aade.mydata.http` wraps a package-private `HttpTransport`. `MydataConfig` owns environment, credentials, base URI and timeouts. `MydataRequest` and `MydataResponse` are immutable value records with defensive copies. The transport builds the target URI and headers, delegates to `java.net.http.HttpClient`, and maps only transport failures to typed exceptions. HTTP statuses are always returned to the caller.

**Tech Stack:** Java 25, Maven, JUnit Jupiter 6.1.3 (test only), `java.net.http.HttpClient`, `com.sun.net.httpserver.HttpServer` for loopback tests. Zero runtime dependencies.

**Spec:** `docs/superpowers/specs/2026-10-21-phase5-http-transport-design.md`

## Global Constraints

- Java 25. Set `JAVA_HOME=C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot` before every Maven command.
- Zero runtime dependencies. Test dependency only: JUnit Jupiter 6.1.3.
- Package root `io.github.marinosagap.aade.mydata`; new package `...mydata.http`.
- ERP channel only. Test base URI `https://mydataapidev.aade.gr/`; production `https://mydatapi.aade.gr/myDATA/`.
- Default connect timeout 10 seconds; default request timeout 60 seconds.
- Authentication headers: `aade-user-id` and `ocp-apim-subscription-key`.
- Request content type `text/xml; charset=UTF-8`; accept `text/xml`.
- No endpoint methods, response-document parsing, retries, async API, Provider channel, logging or streaming.
- No static mutable state. Multiple clients with different credentials must coexist in one JVM.
- Reusable-library rules: no environment/system-property reads, no stdout/stderr, no `System.exit`, no framework coupling and no split packages.
- No `module-info.java` in Phase 5; keep packages module-path friendly and defer the descriptor to the release phase.
- Public API: `MydataClient`, `MydataConfig`, `MydataCredentials`, `MydataEnvironment`, `MydataRequest`, `MydataResponse`, `HttpMethod`, `MydataTransportException` and its three subclasses. Everything else in the package is package-private.
- Every public type and member gets complete Javadoc. `mvn javadoc:javadoc` must stay at exit 0.
- **Do not run `git commit` or `git push`.** End every task at `mvn verify`. The maintainer commits manually.
- Do not change `docs/coverage.md`; Phase 5 adds no XSD types.
- Do not create or update tests outside the tasks below.

## Review Focus

The spec implies these failure modes; they are the most likely to bite a host application. Each gets an explicit test in its owning task.

1. **Two tenants in one JVM.** Two clients with different credentials and base URIs must not share headers, configuration or state. Task 5.
2. **Credential header injection.** CR/LF, other control characters or non-ASCII text in `userId` or `subscriptionKey` must be rejected and never reach an HTTP header. Task 1.
3. **Base-URI override abuse.** Relative, non-HTTP, user-info, query or fragment base URIs must be rejected; a valid override gets exactly one trailing slash. Task 1.
4. **Path escape.** A leading slash, absolute URI, query/fragment or `..` segment must not move the request outside the configured base URI. Tasks 2 and 5.
5. **HTTP status policy.** 3xx, 401, 429 and 5xx must be returned as `MydataResponse`, not thrown or followed. Task 5.

---

## File Structure

### Production

| File | Responsibility |
|---|---|
| `http/MydataEnvironment.java` | `TEST`/`PRODUCTION` constants and their base URIs. |
| `http/MydataCredentials.java` | Immutable user id and subscription key; validation and redacted `toString`. |
| `http/MydataConfig.java` | Immutable configuration record and builder; base-URI normalisation and timeout validation. |
| `http/HttpMethod.java` | `GET`/`POST`. |
| `http/MydataRequest.java` | Immutable request record, factories, path/query/header validation and `with...` copies. |
| `http/MydataResponse.java` | Immutable response record, defensive copies and status/header helpers. |
| `http/MydataTransportException.java` | Public unchecked base exception. |
| `http/MydataConnectionException.java` | DNS/TCP/TLS/IO failure. |
| `http/MydataTimeoutException.java` | Connect or request timeout. |
| `http/MydataInterruptedException.java` | Interrupted send; restores the interrupt flag. |
| `http/RequestUri.java` | Package-private base-URI/path resolver and query encoder. |
| `http/RequestHeaders.java` | Package-private default, authentication and custom header assembly. |
| `http/HttpTransport.java` | Package-private `HttpClient` wrapper; send, status/body mapping, close and exception mapping. |
| `http/MydataClient.java` | Public facade, default/injected `HttpClient` ownership, `send` and `close`. |
| `http/package-info.java` | Package overview, thread-safety and usage example. |

### Tests

| File | Responsibility |
|---|---|
| `http/MydataCredentialsTest.java` | Validation, control/non-ASCII characters and redaction. |
| `http/MydataConfigTest.java` | Environment URLs, required fields, defaults, base-URI normalisation, timeout validation and redaction. |
| `http/MydataRequestTest.java` | Factories, path validation, query accumulation, header validation, equality and defensive copies. |
| `http/MydataResponseTest.java` | Status range, success helper, header lookup, equality and defensive copies. |
| `http/RequestUriTest.java` | Path resolution, query encoding and multi-value order. |
| `http/RequestHeadersTest.java` | Default/auth/custom headers, content-type presence and reserved names. |
| `http/MydataTransportExceptionTest.java` | Hierarchy, message/cause preservation. |
| `http/HttpTestServer.java` | Loopback `HttpServer` helper with request capture. |
| `http/MydataClientTest.java` | Successful send, all statuses, redirects, custom headers, multi-client isolation, ownership, timeout, connection failure, interruption and close semantics. |

---

## Task 1: Configuration value types

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataEnvironment.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataCredentials.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataConfig.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataCredentialsTest.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataConfigTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces:
  - `public enum MydataEnvironment { TEST, PRODUCTION; public URI baseUri(); }`
  - `public record MydataCredentials(String userId, String subscriptionKey)`
  - `public record MydataConfig(MydataEnvironment environment, MydataCredentials credentials, URI baseUri, Duration connectTimeout, Duration requestTimeout)`
  - `public static MydataConfig.Builder MydataConfig.builder()`
  - `public static final class MydataConfig.Builder` with `environment`, `credentials(MydataCredentials)`, `credentials(String, String)`, `baseUri`, `connectTimeout`, `requestTimeout`, `build`.

- [ ] **Step 1: Write the failing credentials tests**

```java
class MydataCredentialsTest {

    @Test
    void rejectsBlankValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("", "key"));
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("user", "  "));
    }

    @Test
    void rejectsHeaderControlCharacters() {
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("user\nid", "key"));
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("user", "key\r\nx: y"));
    }

    @Test
    void redactsTheSubscriptionKey() {
        var credentials = new MydataCredentials("user", "super-secret");
        assertEquals("MydataCredentials[userId=user, subscriptionKey=***]",
                credentials.toString());
        assertFalse(credentials.toString().contains("super-secret"));
    }
}
```

- [ ] **Step 2: Write the failing config tests**

```java
class MydataConfigTest {

    @Test
    void environmentBaseUrisAreExact() {
        assertEquals(URI.create("https://mydataapidev.aade.gr/"),
                MydataEnvironment.TEST.baseUri());
        assertEquals(URI.create("https://mydatapi.aade.gr/myDATA/"),
                MydataEnvironment.PRODUCTION.baseUri());
    }

    @Test
    void requiresEnvironmentAndCredentials() {
        assertThrows(IllegalArgumentException.class,
                () -> MydataConfig.builder().credentials("user", "key").build());
        assertThrows(IllegalArgumentException.class,
                () -> MydataConfig.builder().environment(MydataEnvironment.TEST).build());
    }

    @Test
    void appliesDefaults() {
        MydataConfig config = MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "key")
                .build();
        assertEquals(MydataEnvironment.TEST.baseUri(), config.baseUri());
        assertEquals(Duration.ofSeconds(10), config.connectTimeout());
        assertEquals(Duration.ofSeconds(60), config.requestTimeout());
    }

    @Test
    void normalisesTheBaseUriOverride() {
        MydataConfig config = MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "key")
                .baseUri(URI.create("http://127.0.0.1:8080/api"))
                .build();
        assertEquals(URI.create("http://127.0.0.1:8080/api/"), config.baseUri());
    }

    @Test
    void rejectsUnsafeBaseUris() {
        for (String uri : List.of(
                "relative/path",
                "ftp://example.com/",
                "http://user:pass@example.com/",
                "http://example.com/api?x=1",
                "http://example.com/api#frag")) {
            assertThrows(IllegalArgumentException.class,
                    () -> MydataConfig.builder()
                            .environment(MydataEnvironment.TEST)
                            .credentials("user", "key")
                            .baseUri(URI.create(uri))
                            .build(), uri);
        }
    }

    @Test
    void rejectsNonPositiveTimeouts() {
        assertThrows(IllegalArgumentException.class,
                () -> MydataConfig.builder()
                        .environment(MydataEnvironment.TEST)
                        .credentials("user", "key")
                        .connectTimeout(Duration.ZERO)
                        .build());
        assertThrows(IllegalArgumentException.class,
                () -> MydataConfig.builder()
                        .environment(MydataEnvironment.TEST)
                        .credentials("user", "key")
                        .requestTimeout(Duration.ofSeconds(-1))
                        .build());
    }

    @Test
    void configToStringDoesNotContainTheKey() {
        MydataConfig config = MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "super-secret")
                .build();
        assertFalse(config.toString().contains("super-secret"));
    }
}
```

- [ ] **Step 3: Run tests to verify they fail**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataCredentialsTest,MydataConfigTest test
```

Expected: compilation failure because the three types do not exist.

- [ ] **Step 4: Implement the configuration types**

`MydataEnvironment` holds the two exact `URI` constants and exposes `baseUri()`.

`MydataCredentials`:

- canonical constructor rejects `null`, blank, and every character outside printable ASCII (`U+0020`-`U+007E`), including CR/LF and the non-ASCII text the JDK header builder refuses;
- keeps values unchanged otherwise;
- overrides `toString()` exactly as the test expects.

`MydataConfig`:

- record canonical constructor requires non-null `environment`, `credentials`, `baseUri`, `connectTimeout`, `requestTimeout`;
- requires positive durations;
- normalises `baseUri`: absolute, scheme `http`/`https`, no user-info/query/fragment, host present, exactly one trailing slash, using `URI.normalize()` before the trailing-slash adjustment;
- builder stores no defaults for environment/credentials, defaults to 10s/60s, and uses the environment URI when no override is set;
- `build()` rejects a missing environment or credentials with `IllegalArgumentException` before resolving the environment URI, then delegates all validation to the record constructor;
- Javadoc documents the environment values, defaults, override rules and redaction.

- [ ] **Step 5: Run tests to verify they pass**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataCredentialsTest,MydataConfigTest test
```

Expected: PASS.

- [ ] **Step 6: Run the full build**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS. Do not commit.

---

## Task 2: Request and response value types

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/HttpMethod.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataRequest.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataResponse.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataRequestTest.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataResponseTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces:
  - `public enum HttpMethod { GET, POST }`
  - `public record MydataRequest(HttpMethod method, String path, Map<String, List<String>> query, Map<String, String> headers, byte[] body)`
  - `public static MydataRequest MydataRequest.get(String path)`
  - `public static MydataRequest MydataRequest.post(String path, byte[] body)`
  - `public MydataRequest withQuery(String name, String value)`
  - `public MydataRequest withQuery(String name, List<String> values)`
  - `public MydataRequest withHeader(String name, String value)`
  - `public record MydataResponse(int statusCode, Map<String, List<String>> headers, byte[] body)`
  - `public boolean MydataResponse.isSuccessful()`
  - `public Optional<String> MydataResponse.firstHeader(String name)`
  - `public String MydataResponse.bodyAsUtf8()`

- [ ] **Step 1: Write the failing request tests**

```java
class MydataRequestTest {

    @Test
    void getHasNoBody() {
        MydataRequest request = MydataRequest.get("SendInvoices");
        assertEquals(HttpMethod.GET, request.method());
        assertEquals("SendInvoices", request.path());
        assertArrayEquals(new byte[0], request.body());
    }

    @Test
    void postKeepsBodyBytesAndCopiesThemDefensively() {
        byte[] body = "xml".getBytes(UTF_8);
        MydataRequest request = MydataRequest.post("SendInvoices", body);
        body[0] = 'X';
        assertArrayEquals("xml".getBytes(UTF_8), request.body());

        byte[] returned = request.body();
        returned[0] = 'X';
        assertArrayEquals("xml".getBytes(UTF_8), request.body());
    }

    @Test
    void recordsWithEqualBytesAreEqual() {
        assertEquals(
                MydataRequest.post("SendInvoices", "xml".getBytes(UTF_8)),
                MydataRequest.post("SendInvoices", "xml".getBytes(UTF_8)));
        assertEquals(
                MydataRequest.post("SendInvoices", "xml".getBytes(UTF_8)).hashCode(),
                MydataRequest.post("SendInvoices", "xml".getBytes(UTF_8)).hashCode());
    }

    @Test
    void rejectsUnsafePaths() {
        for (String path : List.of(
                "", " ", "/SendInvoices", "https://evil.example/SendInvoices",
                "SendInvoices?x=1", "SendInvoices#frag", "../SendInvoices",
                "a/../SendInvoices", "a//b")) {
            assertThrows(IllegalArgumentException.class,
                    () -> MydataRequest.get(path), path);
        }
    }

    @Test
    void rejectsGetWithBody() {
        assertThrows(IllegalArgumentException.class,
                () -> new MydataRequest(
                        HttpMethod.GET, "SendInvoices", Map.of(), Map.of(),
                        "body".getBytes(UTF_8)));
    }

    @Test
    void withQueryAppendsValuesInOrder() {
        MydataRequest request = MydataRequest.get("RequestDocs")
                .withQuery("mark", "1")
                .withQuery("mark", "2")
                .withQuery("dateFrom", "01/01/2026");
        assertEquals(List.of("1", "2"), request.query().get("mark"));
        assertEquals(List.of("mark", "dateFrom"),
                List.copyOf(request.query().keySet()));
    }

    @Test
    void withHeaderReplacesCaseInsensitivelyAndLowercasesNames() {
        MydataRequest request = MydataRequest.get("SendInvoices")
                .withHeader("X-Trace", "one")
                .withHeader("x-trace", "two");
        assertEquals(Map.of("x-trace", "two"), request.headers());
    }

    @Test
    void rejectsReservedHeaders() {
        for (String name : List.of(
                "aade-user-id", "Ocp-Apim-Subscription-Key", "Accept",
                "Content-Type", "Host", "Content-Length")) {
            assertThrows(IllegalArgumentException.class,
                    () -> MydataRequest.get("SendInvoices")
                            .withHeader(name, "value"), name);
        }
    }
}
```

- [ ] **Step 2: Write the failing response tests**

```java
class MydataResponseTest {

    @Test
    void successIsOnlyTwoHundreds() {
        assertTrue(response(200, new byte[0]).isSuccessful());
        assertTrue(response(204, new byte[0]).isSuccessful());
        assertFalse(response(199, new byte[0]).isSuccessful());
        assertFalse(response(302, new byte[0]).isSuccessful());
        assertFalse(response(500, new byte[0]).isSuccessful());
    }

    @Test
    void firstHeaderIsCaseInsensitive() {
        MydataResponse response = new MydataResponse(
                200,
                Map.of("x-reply", List.of("one", "two")),
                new byte[0]);
        assertEquals(Optional.of("one"), response.firstHeader("X-Reply"));
        assertEquals(Optional.of("one"), response.firstHeader("x-reply"));
        assertEquals(Optional.empty(), response.firstHeader("missing"));
    }

    @Test
    void copiesHeadersAndBodyDefensively() {
        byte[] body = "hello".getBytes(UTF_8);
        MydataResponse response = new MydataResponse(
                200, Map.of("x-test", List.of("value")), body);
        body[0] = 'X';
        assertEquals("hello", response.bodyAsUtf8());

        byte[] returned = response.body();
        returned[0] = 'X';
        assertEquals("hello", response.bodyAsUtf8());
    }

    @Test
    void rejectsInvalidStatusCodes() {
        assertThrows(IllegalArgumentException.class,
                () -> new MydataResponse(99, Map.of(), new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> new MydataResponse(600, Map.of(), new byte[0]));
    }
}
```

- [ ] **Step 3: Run tests to verify they fail**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataRequestTest,MydataResponseTest test
```

Expected: compilation failure because the types do not exist.

- [ ] **Step 4: Implement `HttpMethod`, `MydataRequest` and `MydataResponse`**

`MydataRequest`:

- canonical constructor validates `method`, path, query, headers and body;
- path regex: `[A-Za-z0-9._~-]+(?:/[A-Za-z0-9._~-]+)*`; additionally reject `.` and `..` segments;
- `GET` with a non-empty body is rejected; `POST` may have an empty body;
- `query` is deep-copied into a `LinkedHashMap`; names are non-blank, lists are non-empty, values are non-null; order is preserved;
- `headers` is copied into a `LinkedHashMap` with lowercase names; names must match an HTTP token and values must contain printable ASCII only, which rejects CR/LF and the values the JDK header builder refuses;
- reserved header names are rejected in `withHeader` and the canonical constructor using a package-private `Set<String>` containing the eleven names in the spec; `RequestHeaders` reuses that set in Task 3;
- `withQuery` appends; `withHeader` replaces case-insensitively;
- `body()` returns `body.clone()`;
- overrides `equals`, `hashCode` and `toString`; `toString` prints the body length, never the bytes.

`MydataResponse`:

- canonical constructor requires status 100–599, deep-copies headers into lowercase names with immutable value lists, merges repeated names, and clones the body;
- `firstHeader` matches case-insensitively and returns the first value;
- `body()` clones; `bodyAsUtf8()` uses `StandardCharsets.UTF_8`;
- overrides `equals`, `hashCode` and `toString`; `toString` prints status, header count and body length.

- [ ] **Step 5: Run tests to verify they pass**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataRequestTest,MydataResponseTest test
```

Expected: PASS.

- [ ] **Step 6: Run the full build**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS. Do not commit.

---

## Task 3: URI and header builders

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/RequestUri.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/RequestHeaders.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/RequestUriTest.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/RequestHeadersTest.java`

**Interfaces:**
- Consumes: `MydataCredentials`, `MydataRequest` query/header maps and its package-private reserved-header set.
- Produces:
  - `final class RequestUri { static URI resolve(URI baseUri, String path, Map<String, List<String>> query); }`
  - `final class RequestHeaders { static Map<String, String> build(MydataCredentials credentials, byte[] body, Map<String, String> custom); }`

- [ ] **Step 1: Write the failing URI tests**

```java
class RequestUriTest {

    private static final URI BASE = URI.create("https://mydatapi.aade.gr/myDATA/");

    @Test
    void appendsTheRelativePath() {
        assertEquals(URI.create("https://mydatapi.aade.gr/myDATA/SendInvoices"),
                RequestUri.resolve(BASE, "SendInvoices", Map.of()));
    }

    @Test
    void encodesAndOrdersQueryValues() {
        URI uri = RequestUri.resolve(BASE, "RequestDocs", Map.of(
                "mark", List.of("1", "2"),
                "dateFrom", List.of("01/01/2026")));
        assertEquals("mark=1&mark=2&dateFrom=01%2F01%2F2026", uri.getRawQuery());
    }

    @Test
    void encodesUtf8Values() {
        URI uri = RequestUri.resolve(BASE, "RequestDocs",
                Map.of("name", List.of("Αθήνα")));
        assertEquals("name=%CE%91%CE%B8%CE%AE%CE%BD%CE%B1", uri.getRawQuery());
    }

    @Test
    void omitsTheQuestionMarkWhenThereIsNoQuery() {
        assertEquals(null,
                RequestUri.resolve(BASE, "SendInvoices", Map.of()).getRawQuery());
    }
}
```

- [ ] **Step 2: Write the failing header tests**

```java
class RequestHeadersTest {

    private static final MydataCredentials CREDENTIALS =
            new MydataCredentials("user", "secret");

    @Test
    void addsAuthenticationAndDefaults() {
        Map<String, String> headers = RequestHeaders.build(
                CREDENTIALS, new byte[0], Map.of());
        assertEquals("user", headers.get("aade-user-id"));
        assertEquals("secret", headers.get("ocp-apim-subscription-key"));
        assertEquals("text/xml", headers.get("accept"));
        assertEquals("aade-mydata-java", headers.get("user-agent"));
        assertFalse(headers.containsKey("content-type"));
    }

    @Test
    void addsContentTypeOnlyWhenThereIsABody() {
        Map<String, String> headers = RequestHeaders.build(
                CREDENTIALS, "xml".getBytes(UTF_8), Map.of());
        assertEquals("text/xml; charset=UTF-8", headers.get("content-type"));
    }

    @Test
    void keepsCustomHeadersAndNormalisesTheirNames() {
        Map<String, String> headers = RequestHeaders.build(
                CREDENTIALS, new byte[0], Map.of("X-Trace", "abc"));
        assertEquals("abc", headers.get("x-trace"));
    }

    @Test
    void rejectsReservedCustomHeaders() {
        for (String name : List.of(
                "aade-user-id", "Ocp-Apim-Subscription-Key", "Accept",
                "Content-Type", "User-Agent", "Host", "Content-Length")) {
            assertThrows(IllegalArgumentException.class,
                    () -> RequestHeaders.build(
                            CREDENTIALS, new byte[0], Map.of(name, "value")),
                    name);
        }
    }
}
```

- [ ] **Step 3: Run tests to verify they fail**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=RequestUriTest,RequestHeadersTest test
```

Expected: compilation failure because the classes do not exist.

- [ ] **Step 4: Implement `RequestUri` and `RequestHeaders`**

`RequestUri.resolve`:

- concatenates `baseUri.toString() + path`;
- appends `?` followed by encoded name/value pairs only when the query is non-empty;
- encodes names and values with `URLEncoder.encode(value, StandardCharsets.UTF_8)`;
- joins pairs with `&` and preserves map/list iteration order;
- returns `URI.create(...)`.

`RequestHeaders.build`:

- creates a `LinkedHashMap`;
- puts `aade-user-id`, `ocp-apim-subscription-key`, `accept: text/xml`, `user-agent: aade-mydata-java`;
- puts `content-type: text/xml; charset=UTF-8` only when `body.length > 0`;
- normalises every custom header name to lowercase with `Locale.ROOT`;
- rejects a reserved name, matched case-insensitively, with `IllegalArgumentException` before putting custom headers;
- returns an unmodifiable map.

- [ ] **Step 5: Run tests to verify they pass**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=RequestUriTest,RequestHeadersTest test
```

Expected: PASS.

- [ ] **Step 6: Run the full build**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS. Do not commit.

---

## Task 4: Transport exceptions

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataTransportException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataConnectionException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataTimeoutException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataInterruptedException.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataTransportExceptionTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces:
  - `public class MydataTransportException extends RuntimeException` with `(String)` and `(String, Throwable)` constructors.
  - `public final class MydataConnectionException extends MydataTransportException` with the same constructors.
  - `public final class MydataTimeoutException extends MydataTransportException` with the same constructors.
  - `public final class MydataInterruptedException extends MydataTransportException` with the same constructors.

- [ ] **Step 1: Write the failing exception tests**

```java
class MydataTransportExceptionTest {

    @Test
    void subtypesShareTheTransportBase() {
        assertTrue(new MydataConnectionException("x") instanceof MydataTransportException);
        assertTrue(new MydataTimeoutException("x") instanceof MydataTransportException);
        assertTrue(new MydataInterruptedException("x") instanceof MydataTransportException);
    }

    @Test
    void preservesMessageAndCause() {
        IOException cause = new IOException("boom");
        MydataConnectionException exception =
                new MydataConnectionException("failed", cause);
        assertEquals("failed", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataTransportExceptionTest test
```

Expected: compilation failure because the exception types do not exist.

- [ ] **Step 3: Implement the exception hierarchy**

- Each class has `serialVersionUID = 1L`.
- The base is non-final; the three subclasses are final.
- Constructors delegate to `super`.
- Javadoc explains when each exception is thrown and that the interrupt flag is restored for `MydataInterruptedException`.

- [ ] **Step 4: Run test to verify it passes**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataTransportExceptionTest test
```

Expected: PASS.

- [ ] **Step 5: Run the full build**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS. Do not commit.

---

## Task 5: Client successful path and HTTP status policy

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/HttpTransport.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/MydataClient.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/http/HttpTestServer.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataClientTest.java`

**Interfaces:**
- Consumes: `MydataConfig`, `MydataRequest`, `MydataResponse`, `RequestUri`, `RequestHeaders`, transport exceptions.
- Produces:
  - `public final class MydataClient implements AutoCloseable`
  - `public static MydataClient create(MydataConfig config)`
  - `public static MydataClient create(MydataConfig config, HttpClient httpClient)`
  - `public MydataConfig config()`
  - `public MydataResponse send(MydataRequest request)`
  - `public void close()`
  - package-private `final class HttpTransport implements AutoCloseable` with `HttpTransport(MydataConfig, HttpClient, boolean ownsClient)`, `MydataResponse send(MydataRequest)`, `void close()`.

- [ ] **Step 1: Write the loopback test helper**

`HttpTestServer`:

- starts `HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)`;
- context `/`, default executor, `start()`;
- exposes `URI baseUri()` as `http://127.0.0.1:<port>/`;
- implements `AutoCloseable` with `server.stop(0)`;
- provides `static byte[] readBody(HttpExchange)` and a captured-request record containing method, URI, headers and body.

- [ ] **Step 2: Write the failing successful-path tests**

```java
class MydataClientTest {

    private static MydataConfig config(URI baseUri) {
        return MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "secret")
                .baseUri(baseUri)
                .requestTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Test
    void sendsAuthenticatedXmlWithQuery() throws Exception {
        AtomicReference<CapturedRequest> captured = new AtomicReference<>();
        byte[] xml = "<InvoicesDoc>Αθήνα</InvoicesDoc>".getBytes(UTF_8);

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(CapturedRequest.read(exchange));
            byte[] reply = "ok".getBytes(UTF_8);
            exchange.getResponseHeaders().add("X-Reply", "yes");
            exchange.sendResponseHeaders(200, reply.length);
            exchange.getResponseBody().write(reply);
            exchange.close();
        });
             MydataClient client = MydataClient.create(config(server.baseUri()))) {

            MydataResponse response = client.send(
                    MydataRequest.post("SendInvoices", xml)
                            .withQuery("mark", "123")
                            .withQuery("dateFrom", "01/01/2026"));

            assertEquals(200, response.statusCode());
            assertEquals("ok", response.bodyAsUtf8());
            assertEquals(Optional.of("yes"), response.firstHeader("X-Reply"));

            CapturedRequest request = captured.get();
            assertEquals("POST", request.method());
            assertEquals("/SendInvoices", request.uri().getPath());
            assertEquals("mark=123&dateFrom=01%2F01%2F2026",
                    request.uri().getRawQuery());
            assertEquals("user", request.header("aade-user-id"));
            assertEquals("secret", request.header("ocp-apim-subscription-key"));
            assertEquals("text/xml", request.header("accept"));
            assertEquals("text/xml; charset=UTF-8", request.header("content-type"));
            assertEquals("aade-mydata-java", request.header("user-agent"));
            assertArrayEquals(xml, request.body());
        }
    }
}
```

- [ ] **Step 3: Write the failing status-policy tests**

```java
    @Test
    void returnsEveryHttpStatusWithoutThrowing() throws Exception {
        for (int status : List.of(200, 204, 302, 400, 401, 403, 429, 500)) {
            try (HttpTestServer server = HttpTestServer.start(exchange -> {
                if (status == 204) {
                    exchange.sendResponseHeaders(204, -1);
                } else {
                    byte[] body = ("status-" + status).getBytes(UTF_8);
                    exchange.sendResponseHeaders(status, body.length);
                    exchange.getResponseBody().write(body);
                }
                exchange.close();
            });
                 MydataClient client = MydataClient.create(config(server.baseUri()))) {

                MydataResponse response = assertDoesNotThrow(
                        () -> client.send(MydataRequest.get("SendInvoices")));
                assertEquals(status, response.statusCode());
            }
        }
    }

    @Test
    void doesNotFollowRedirects() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            requests.incrementAndGet();
            exchange.getResponseHeaders().add("Location", "/target");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });
             MydataClient client = MydataClient.create(config(server.baseUri()))) {

            MydataResponse response = client.send(MydataRequest.get("SendInvoices"));
            assertEquals(302, response.statusCode());
            assertEquals(1, requests.get());
        }
    }
```

- [ ] **Step 4: Write the failing isolation, ownership and close tests**

```java
    @Test
    void twoClientsKeepTheirCredentialsAndBaseUrisSeparate() throws Exception {
        AtomicReference<String> firstUser = new AtomicReference<>();
        AtomicReference<String> secondUser = new AtomicReference<>();

        try (HttpTestServer first = HttpTestServer.start(exchange -> {
            firstUser.set(exchange.getRequestHeaders().getFirst("aade-user-id"));
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
             HttpTestServer second = HttpTestServer.start(exchange -> {
                 secondUser.set(exchange.getRequestHeaders().getFirst("aade-user-id"));
                 exchange.sendResponseHeaders(200, -1);
                 exchange.close();
             });
             MydataClient firstClient = MydataClient.create(config(first.baseUri()));
             MydataClient secondClient = MydataClient.create(
                     MydataConfig.builder()
                             .environment(MydataEnvironment.TEST)
                             .credentials("other", "other-secret")
                             .baseUri(second.baseUri())
                             .build())) {

            firstClient.send(MydataRequest.get("SendInvoices"));
            secondClient.send(MydataRequest.get("SendInvoices"));

            assertEquals("user", firstUser.get());
            assertEquals("other", secondUser.get());
        }
    }

    @Test
    void injectedHttpClientIsNotClosed() throws Exception {
        HttpClient external = HttpClient.newHttpClient();
        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        })) {
            MydataClient client = MydataClient.create(config(server.baseUri()), external);
            client.close();

            HttpResponse<String> response = external.send(
                    HttpRequest.newBuilder(server.baseUri().resolve("ping"))
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
        }
    }

    @Test
    void closeIsIdempotentAndSendAfterCloseFails() {
        MydataClient client = MydataClient.create(
                config(URI.create("http://127.0.0.1:1/")));
        client.close();
        assertDoesNotThrow(client::close);
        assertThrows(IllegalStateException.class,
                () -> client.send(MydataRequest.get("SendInvoices")));
    }

    @Test
    void createRejectsANullHttpClient() {
        MydataConfig config = config(URI.create("http://127.0.0.1:1/"));
        assertThrows(NullPointerException.class,
                () -> MydataClient.create(config, null));
    }
```

- [ ] **Step 5: Run tests to verify they fail**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataClientTest test
```

Expected: compilation failure because `MydataClient` and the helper do not exist.

- [ ] **Step 6: Implement `HttpTransport` and `MydataClient`**

`HttpTransport`:

- fields: `MydataConfig config`, `HttpClient httpClient`, `boolean ownsClient`, `AtomicBoolean closed`;
- `send`:

  1. reject `null` request;
  2. throw `IllegalStateException` when closed;
  3. build `URI` with `RequestUri.resolve`;
  4. copy `request.body()` once;
  5. build headers with `RequestHeaders.build`;
  6. build `HttpRequest` with `method.name()`, `timeout(config.requestTimeout())` and `BodyPublishers.noBody()` or `ofByteArray(body)`;
  7. call `httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray())`;
  8. return `new MydataResponse(status, response.headers().map(), response.body())`;

- catch `InterruptedException` first, restore the interrupt flag and throw `MydataInterruptedException`;
- catch `IOException` and throw `MydataConnectionException` (timeout refinement is Task 6);
- exception messages include method and URI only;
- `close` uses `closed.compareAndSet(false, true)` and calls `httpClient.close()` only when `ownsClient`.

`MydataClient`:

- private constructor takes config, client and ownership flag;
- `create(config)` builds `HttpClient.newBuilder().connectTimeout(config.connectTimeout()).followRedirects(HttpClient.Redirect.NEVER).build()` and owns it;
- `create(config, httpClient)` rejects `null` and borrows the client;
- `config()` returns the immutable config;
- `send` delegates to `HttpTransport.send`;
- `close()` delegates.

- [ ] **Step 7: Run tests to verify they pass**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataClientTest test
```

Expected: PASS.

- [ ] **Step 8: Run the full build**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS. Do not commit.

---

## Task 6: Failure paths and lifecycle

**Files:**
- Modify: `src/main/java/io/github/marinosagap/aade/mydata/http/HttpTransport.java`
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/http/MydataClientTest.java`

**Interfaces:**
- Consumes: the Task 5 client and transport.
- Produces: no new public types. The timeout mapping and interruption contract become complete.

- [ ] **Step 1: Write the failing timeout test**

```java
    @Test
    void requestTimeoutBecomesMydataTimeoutException() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            Thread.sleep(500);
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
             MydataClient client = MydataClient.create(
                     MydataConfig.builder()
                             .environment(MydataEnvironment.TEST)
                             .credentials("user", "secret")
                             .baseUri(server.baseUri())
                             .requestTimeout(Duration.ofMillis(50))
                             .build())) {

            assertThrows(MydataTimeoutException.class,
                    () -> client.send(MydataRequest.get("SendInvoices")));
        }
    }
```

- [ ] **Step 2: Write the failing connection test**

```java
    @Test
    void refusedConnectionBecomesMydataConnectionException() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }

        MydataClient client = MydataClient.create(
                config(URI.create("http://127.0.0.1:" + port + "/")));
        try {
            assertThrows(MydataConnectionException.class,
                    () -> client.send(MydataRequest.get("SendInvoices")));
        } finally {
            client.close();
        }
    }
```

- [ ] **Step 3: Write the failing interruption test**

```java
    @Test
    void interruptionRestoresTheFlagAndThrowsMydataInterruptedException() throws Exception {
        CountDownLatch requestStarted = new CountDownLatch(1);
        CountDownLatch releaseServer = new CountDownLatch(1);

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            requestStarted.countDown();
            try {
                releaseServer.await(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        })) {
            MydataClient client = MydataClient.create(
                    config(server.baseUri()));
            AtomicBoolean flagRestored = new AtomicBoolean();
            AtomicReference<Throwable> thrown = new AtomicReference<>();

            Thread worker = new Thread(() -> {
                try {
                    client.send(MydataRequest.get("SendInvoices"));
                } catch (Throwable t) {
                    thrown.set(t);
                    flagRestored.set(Thread.currentThread().isInterrupted());
                }
            });
            worker.start();
            assertTrue(requestStarted.await(2, TimeUnit.SECONDS));
            worker.interrupt();
            worker.join(2000);

            assertInstanceOf(MydataInterruptedException.class, thrown.get());
            assertTrue(flagRestored.get());
            releaseServer.countDown();
            client.close();
        }
    }
```

- [ ] **Step 4: Write the failing no-retry test**

```java
    @Test
    void doesNotRetryAServerError() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            requests.incrementAndGet();
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });
             MydataClient client = MydataClient.create(config(server.baseUri()))) {

            assertEquals(500,
                    client.send(MydataRequest.post(
                            "SendInvoices", "xml".getBytes(UTF_8))).statusCode());
            assertEquals(1, requests.get());
        }
    }
```

- [ ] **Step 5: Run tests to verify they fail**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataClientTest test
```

Expected: timeout test fails because `HttpTimeoutException` is currently mapped to `MydataConnectionException`; the other new tests should fail or expose missing assertions until the catch order is fixed.

- [ ] **Step 6: Refine `HttpTransport`**

- Catch `HttpTimeoutException` before `IOException` and throw `MydataTimeoutException` with the method and URI.
- Keep `InterruptedException` first so an interrupt is never classified as a connection failure.
- Keep the interrupt flag restored.
- Do not add retries or status-based branching.
- Confirm `close()` remains idempotent and that `send` checks the closed flag before building the request.

- [ ] **Step 7: Run tests to verify they pass**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -Dtest=MydataClientTest test
```

Expected: PASS.

- [ ] **Step 8: Run the full build**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS. Do not commit.

---

## Task 7: Documentation and final verification

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/http/package-info.java`
- Modify: `README.md`
- Modify: `CHANGELOG.md`

**Interfaces:**
- Consumes: the complete Phase 5 public API.
- Produces: user-facing documentation and a verified build. No new API.

- [ ] **Step 1: Write `package-info.java`**

Include:

- the package purpose: ERP-channel HTTP transport for other Java applications;
- the immutable configuration and explicit `HttpClient` ownership rule;
- thread safety and close semantics;
- a short usage example with `MydataConfig`, `MydataClient` and `MydataRequest`;
- the non-2xx and no-retry policy;
- a note that endpoint methods and response parsing are Phase 6.

- [ ] **Step 2: Add the README HTTP section**

Add a section before the roadmap:

````markdown
## HTTP

Phase 5 provides the low-level ERP-channel client. Endpoint methods arrive in
Phase 6.

```java
MydataConfig config = MydataConfig.builder()
        .environment(MydataEnvironment.TEST)
        .credentials("aade-user-id", "subscription-key")
        .build();

try (MydataClient client = MydataClient.create(config)) {
    InvoicesDoc document = ...;
    byte[] xml = MydataXml.toBytes(document);
    MydataResponse response = client.send(
            MydataRequest.post("SendInvoices", xml));

    if (!response.isSuccessful()) {
        // Phase 6 maps the status and response body to a typed error.
    }
}
```

- **Authentication** is added by the client; never put the subscription key in
  `withHeader`.
- **Every HTTP status is returned.** 3xx, 401, 429 and 5xx do not throw.
- **Redirects are not followed** by the default client.
- **No automatic retries.** `SendInvoices` is not idempotent.
- **Lifecycle.** `MydataClient` is thread-safe and `close()` is idempotent.
  An injected `HttpClient` is never closed by the library.
- **Multiple tenants.** Create one client per credential/base-URI pair; there is
  no global state.
````

Mark `Phase 5` as `[x]` in the roadmap.

- [ ] **Step 3: Update `CHANGELOG.md`**

Under `[Unreleased]` → `### Added`, append:

```markdown
- Phase 5 HTTP transport and base client:
  - Immutable ERP-channel configuration with test/production environments,
    credentials, base-URI override and connect/request timeouts.
  - `MydataClient` with authenticated `java.net.http.HttpClient` transport,
    explicit client ownership, thread safety and idempotent close.
  - Immutable `MydataRequest`/`MydataResponse` values with defensive copies,
    query encoding and case-insensitive headers.
  - Typed connection, timeout and interruption exceptions; every HTTP status is
    returned without retrying or following redirects.
  - Loopback transport tests; no live AADE calls.
```

- [ ] **Step 4: Run the full test suite**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q verify
```

Expected: PASS.

- [ ] **Step 5: Run Javadoc**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q javadoc:javadoc
```

Expected: exit 0, no warnings.

- [ ] **Step 6: Verify the runtime artifact**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn -q -DskipTests package
jdeps --multi-release 25 --ignore-missing-deps -summary target/aade-mydata-java-0.1.0-SNAPSHOT.jar
mvn -q dependency:list -DincludeScope=runtime
```

Expected:

- `jdeps` reports only JDK modules, including `java.base` and `java.net.http`;
- the runtime dependency list contains no third-party artifact;
- the jar contains the HTTP classes and no test classes.

- [ ] **Step 7: Check the diff and stop**

Run:

```powershell
git status --short
git diff --check
```

Expected: only intended source, test and documentation files; `git diff --check`
prints nothing. Do not commit or push. Report the completed work and propose a
Conventional Commit message for the maintainer.
