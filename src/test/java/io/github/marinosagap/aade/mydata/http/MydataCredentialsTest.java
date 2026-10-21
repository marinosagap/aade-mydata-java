package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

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
    void rejectsCharactersTheJdkCannotEncodeInAHeader() {
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("user\u2028id", "key"));
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("user", "key\u2028"));
        assertThrows(IllegalArgumentException.class,
                () -> new MydataCredentials("user", "κλειδί"));
    }

    @Test
    void redactsTheSubscriptionKey() {
        var credentials = new MydataCredentials("user", "super-secret");
        assertEquals("MydataCredentials[userId=user, subscriptionKey=***]",
                credentials.toString());
        assertFalse(credentials.toString().contains("super-secret"));
    }
}
