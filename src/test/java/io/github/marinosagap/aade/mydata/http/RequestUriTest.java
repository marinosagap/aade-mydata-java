package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RequestUriTest {

    private static final URI BASE = URI.create("https://mydatapi.aade.gr/myDATA/");

    @Test
    void appendsTheRelativePath() {
        assertEquals(URI.create("https://mydatapi.aade.gr/myDATA/SendInvoices"),
                RequestUri.resolve(BASE, "SendInvoices", Map.of()));
    }

    @Test
    void encodesAndOrdersQueryValues() {
        Map<String, List<String>> query = new LinkedHashMap<>();
        query.put("mark", List.of("1", "2"));
        query.put("dateFrom", List.of("01/01/2026"));

        URI uri = RequestUri.resolve(BASE, "RequestDocs", query);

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
        assertNull(RequestUri.resolve(BASE, "SendInvoices", Map.of()).getRawQuery());
    }
}
