package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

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

    @Test
    void rejectsHeaderValuesTheJdkCannotEncode() {
        assertThrows(IllegalArgumentException.class,
                () -> MydataRequest.get("SendInvoices")
                        .withHeader("x-test", "value\u2028"));
        assertThrows(IllegalArgumentException.class,
                () -> MydataRequest.get("SendInvoices")
                        .withHeader("x-test", "emoji \uD83D\uDE00"));
    }
}
