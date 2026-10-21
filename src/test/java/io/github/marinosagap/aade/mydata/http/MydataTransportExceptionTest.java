package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;
import org.junit.jupiter.api.Test;

class MydataTransportExceptionTest {

    @Test
    void subtypesShareTheTransportBase() {
        assertInstanceOf(MydataTransportException.class,
                new MydataConnectionException("x"));
        assertInstanceOf(MydataTransportException.class,
                new MydataTimeoutException("x"));
        assertInstanceOf(MydataTransportException.class,
                new MydataInterruptedException("x"));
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
