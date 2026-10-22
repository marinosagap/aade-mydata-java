package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseError;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MydataFailureTest {

    @Test
    void httpFailureMessageIncludesReason() {
        MydataHttpFailure failure = new MydataHttpFailure(
                response(500, "boom"), "boom");

        assertEquals("HTTP 500: boom", failure.message());
        assertEquals(500, failure.response().statusCode());
    }

    @Test
    void httpFailureNormalisesBlankReasonToNull() {
        MydataHttpFailure failure = new MydataHttpFailure(
                response(503, ""), "   ");

        assertNull(failure.reason());
        assertEquals("HTTP 503", failure.message());
    }

    @Test
    void apiFailureFlattensErrorsInOrder() {
        MydataApiFailure failure = new MydataApiFailure(
                response(400, "error"), errorDocument());

        assertEquals(List.of(
                new ResponseError("first", "201"),
                new ResponseError("second", "202")), failure.errors());
    }

    @Test
    void apiFailureMessageJoinsCodeAndMessage() {
        MydataApiFailure failure = new MydataApiFailure(
                response(400, "error"), errorDocument());

        assertEquals("201: first\n202: second", failure.message());
    }

    @Test
    void apiFailureErrorsAreImmutable() {
        List<ResponseError> errors = new MydataApiFailure(
                response(400, "error"), errorDocument()).errors();

        assertThrows(UnsupportedOperationException.class,
                () -> errors.add(new ResponseError("third", "203")));
    }

    @Test
    void apiFailureWithNoErrorsFallsBackToStatus() {
        ResponseDoc document = new ResponseDoc(List.of(new AadeResponse(
                1, null, 100L, null, null, null, null, null, null, null,
                null, ResponseStatusCode.SUCCESS)));

        MydataApiFailure failure = new MydataApiFailure(
                response(400, "error"), document);

        assertTrue(failure.errors().isEmpty());
        assertEquals("HTTP 400", failure.message());
    }

    @Test
    void protocolFailureRequiresResponseAndMessage() {
        RuntimeException cause = new RuntimeException("cause");
        MydataProtocolFailure failure = new MydataProtocolFailure(
                response(200, "<bad>"), "bad response", cause);

        assertEquals("bad response", failure.message());
        assertEquals(200, failure.response().statusCode());
        assertNotNull(failure.cause());
    }

    @Test
    void everyFailureRequiresResponse() {
        assertThrows(NullPointerException.class,
                () -> new MydataHttpFailure(null, "x"));
        assertThrows(NullPointerException.class,
                () -> new MydataApiFailure(null, errorDocument()));
        assertThrows(NullPointerException.class,
                () -> new MydataApiFailure(response(400, "x"), null));
        assertThrows(NullPointerException.class,
                () -> new MydataProtocolFailure(null, "x", null));
        assertThrows(NullPointerException.class,
                () -> new MydataProtocolFailure(response(200, "x"), null, null));
    }

    private static ResponseDoc errorDocument() {
        return new ResponseDoc(List.of(
                new AadeResponse(1, null, null, null, null, null, null,
                        null, null, null,
                        new ResponseErrors(List.of(
                                new ResponseError("first", "201"))),
                        ResponseStatusCode.VALIDATION_ERROR),
                new AadeResponse(2, null, null, null, null, null, null,
                        null, null, null,
                        new ResponseErrors(List.of(
                                new ResponseError("second", "202"))),
                        ResponseStatusCode.VALIDATION_ERROR)));
    }

    private static MydataResponse response(int status, String body) {
        return new MydataResponse(status, Map.of(), body.getBytes(UTF_8));
    }
}
