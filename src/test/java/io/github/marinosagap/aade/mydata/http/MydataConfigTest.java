package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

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
