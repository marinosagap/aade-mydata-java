package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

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

    private static MydataResponse response(int status, byte[] body) {
        return new MydataResponse(status, Map.of(), body);
    }
}
