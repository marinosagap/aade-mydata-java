package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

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
