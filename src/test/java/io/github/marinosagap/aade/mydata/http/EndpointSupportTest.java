package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseError;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;
import io.github.marinosagap.aade.mydata.xml.MydataXml;
import io.github.marinosagap.aade.mydata.xml.MydataXmlException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EndpointSupportTest {

    private static final RequestedDoc REQUESTED_DOC =
            new RequestedDoc(null, null, null, null, null, null);
    private static final String REQUESTED_DOC_XML = MydataXml.toXml(REQUESTED_DOC);

    private static final ResponseDoc SUCCESS_DOC = new ResponseDoc(List.of(
            new AadeResponse(1, null, 100L, null, null, null, null,
                    null, null, null, null, ResponseStatusCode.SUCCESS)));
    private static final String SUCCESS_XML = MydataXml.toXml(SUCCESS_DOC);

    private static final ResponseDoc ERROR_DOC = new ResponseDoc(List.of(
            new AadeResponse(1, null, null, null, null, null, null,
                    null, null, null,
                    new ResponseErrors(List.of(
                            new ResponseError("Invalid invoice", "201"))),
                    ResponseStatusCode.VALIDATION_ERROR)));
    private static final String ERROR_XML = MydataXml.toXml(ERROR_DOC);

    @Test
    void successfulExpectedDocumentIsSuccess() {
        MydataResponse response = response(200, REQUESTED_DOC_XML);

        MydataResult<RequestedDoc> result =
                EndpointSupport.read(response, RequestedDoc.class);

        assertTrue(result.isSuccess());
        assertEquals(REQUESTED_DOC,
                assertInstanceOf(MydataResult.Success.class, result).value());
    }

    @Test
    void successfulResponseDocWithErrorsIsStillSuccess() {
        MydataResponse response = response(200, ERROR_XML);

        MydataResult<ResponseDoc> result =
                EndpointSupport.read(response, ResponseDoc.class);

        assertTrue(result.isSuccess());
        assertEquals(ERROR_DOC,
                assertInstanceOf(MydataResult.Success.class, result).value());
    }

    @Test
    void non2xxResponseDocIsApiFailure() {
        MydataResponse response = response(400, ERROR_XML);

        MydataResult<ResponseDoc> result =
                EndpointSupport.read(response, ResponseDoc.class);

        MydataApiFailure failure = assertInstanceOf(
                MydataApiFailure.class, failure(result));
        assertEquals(ERROR_DOC, failure.document());
        assertArrayEquals(response.body(), failure.response().body());
        assertEquals(1, failure.errors().size());
        assertEquals("201: Invalid invoice", failure.message());
    }

    @Test
    void non2xxResponseDocWithoutErrorsIsApiFailure() {
        MydataResponse response = response(400, SUCCESS_XML);

        MydataApiFailure failure = assertInstanceOf(
                MydataApiFailure.class,
                failure(EndpointSupport.read(response, ResponseDoc.class)));

        assertEquals(SUCCESS_DOC, failure.document());
        assertTrue(failure.errors().isEmpty());
        assertEquals("HTTP 400", failure.message());
    }

    @Test
    void non2xxPlainTextIsHttpFailure() {
        MydataResponse response = response(500, "boom");

        MydataHttpFailure failure = assertInstanceOf(
                MydataHttpFailure.class,
                failure(EndpointSupport.read(response, ResponseDoc.class)));

        assertEquals(500, failure.response().statusCode());
        assertArrayEquals(response.body(), failure.response().body());
        assertEquals("boom", failure.reason());
        assertEquals("HTTP 500: boom", failure.message());
    }

    @Test
    void non2xxEmptyBodyIsHttpFailure() {
        MydataResponse response = response(503, "");

        MydataHttpFailure failure = assertInstanceOf(
                MydataHttpFailure.class,
                failure(EndpointSupport.read(response, ResponseDoc.class)));

        assertNull(failure.reason());
        assertEquals("HTTP 503", failure.message());
    }

    @Test
    void non2xxMarkupIsHttpFailureWithoutReason() {
        MydataResponse response = response(502, "<html>bad gateway</html>");

        MydataHttpFailure failure = assertInstanceOf(
                MydataHttpFailure.class,
                failure(EndpointSupport.read(response, ResponseDoc.class)));

        assertNull(failure.reason());
        assertEquals("HTTP 502", failure.message());
    }

    @Test
    void malformed2xxIsProtocolFailure() {
        MydataResponse response = response(200, "<not-xml");

        MydataProtocolFailure failure = assertInstanceOf(
                MydataProtocolFailure.class,
                failure(EndpointSupport.read(response, RequestedDoc.class)));

        assertEquals(response, failure.response());
        assertInstanceOf(MydataXmlException.class, failure.cause());
        assertNotNull(failure.message());
    }

    @Test
    void expectedResponseDocMalformedIsProtocolFailure() {
        MydataResponse response = response(200, "<not-xml");

        MydataProtocolFailure failure = assertInstanceOf(
                MydataProtocolFailure.class,
                failure(EndpointSupport.read(response, ResponseDoc.class)));

        assertEquals(response, failure.response());
        assertInstanceOf(MydataXmlException.class, failure.cause());
    }

    @Test
    void unexpectedResponseDocWithErrorsIsApiFailure() {
        MydataResponse response = response(200, ERROR_XML);

        MydataApiFailure failure = assertInstanceOf(
                MydataApiFailure.class,
                failure(EndpointSupport.read(response, RequestedDoc.class)));

        assertEquals(ERROR_DOC, failure.document());
        assertEquals(1, failure.errors().size());
    }

    @Test
    void unexpectedResponseDocWithoutErrorsIsProtocolFailure() {
        MydataResponse response = response(200, SUCCESS_XML);

        MydataProtocolFailure failure = assertInstanceOf(
                MydataProtocolFailure.class,
                failure(EndpointSupport.read(response, RequestedDoc.class)));

        assertEquals(response, failure.response());
        assertInstanceOf(MydataXmlException.class, failure.cause());
    }

    private static MydataFailure failure(MydataResult<?> result) {
        return assertInstanceOf(MydataResult.Failure.class, result).failure();
    }

    private static MydataResponse response(int status, String body) {
        return new MydataResponse(status, Map.of(), body.getBytes(UTF_8));
    }
}
