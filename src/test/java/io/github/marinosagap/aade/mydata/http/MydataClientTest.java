package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.ServerSocket;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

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
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        byte[] xml = "<InvoicesDoc>Αθήνα</InvoicesDoc>".getBytes(UTF_8);

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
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

            HttpTestServer.CapturedRequest request = captured.get();
            assertEquals("POST", request.method());
            assertEquals("/SendInvoices", request.uri().getPath());
            assertEquals("mark=123&dateFrom=01%2F01%2F2026",
                    request.uri().getRawQuery());
            assertEquals("user", request.header("aade-user-id"));
            assertEquals("secret", request.header("ocp-apim-subscription-key"));
            assertEquals("text/xml", request.header("accept"));
            assertEquals("text/xml; charset=UTF-8",
                    request.header("content-type"));
            assertEquals("aade-mydata-java", request.header("user-agent"));
            assertArrayEquals(xml, request.body());
        }
    }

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
                 secondUser.set(
                         exchange.getRequestHeaders().getFirst("aade-user-id"));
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
            MydataClient client = MydataClient.create(
                    config(server.baseUri()), external);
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

    @Test
    void sendRejectsANullRequestBeforeConnecting() {
        MydataClient client = MydataClient.create(
                config(URI.create("http://127.0.0.1:1/")));
        try {
            assertThrows(NullPointerException.class,
                    () -> client.send(null));
        } finally {
            client.close();
        }
    }

    @Test
    void requestTimeoutBecomesMydataTimeoutException() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            try {
                exchange.sendResponseHeaders(200, -1);
            } finally {
                exchange.close();
            }
        })) {
            MydataConfig config = MydataConfig.builder()
                    .environment(MydataEnvironment.TEST)
                    .credentials("user", "secret")
                    .baseUri(server.baseUri())
                    .requestTimeout(Duration.ofMillis(50))
                    .build();
            try (MydataClient client = MydataClient.create(config)) {
                assertThrows(MydataTimeoutException.class,
                        () -> client.send(
                                MydataRequest.get("SendInvoices")));
            } finally {
                release.countDown();
            }
        }
    }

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

    @Test
    void interruptionRestoresTheFlagAndThrowsMydataInterruptedException()
            throws Exception {
        CountDownLatch requestStarted = new CountDownLatch(1);
        CountDownLatch releaseServer = new CountDownLatch(1);

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            requestStarted.countDown();
            try {
                releaseServer.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            try {
                exchange.sendResponseHeaders(200, -1);
            } finally {
                exchange.close();
            }
        })) {
            MydataClient client = MydataClient.create(config(server.baseUri()));
            AtomicBoolean flagRestored = new AtomicBoolean();
            AtomicReference<Throwable> thrown = new AtomicReference<>();
            Thread worker = new Thread(() -> {
                try {
                    client.send(MydataRequest.get("SendInvoices"));
                } catch (Throwable failure) {
                    thrown.set(failure);
                    flagRestored.set(Thread.currentThread().isInterrupted());
                }
            });
            try {
                worker.start();
                assertTrue(requestStarted.await(5, TimeUnit.SECONDS));
                worker.interrupt();
                worker.join(5000);

                assertInstanceOf(MydataInterruptedException.class, thrown.get());
                assertTrue(flagRestored.get());
            } finally {
                releaseServer.countDown();
                worker.interrupt();
                client.close();
            }
        }
    }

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
}
