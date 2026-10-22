package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class MydataResultTest {

    @Test
    void successCarriesValueAndReportsSuccess() {
        MydataResult<String> result = MydataResult.success("value");

        assertTrue(result.isSuccess());
        assertEquals("value",
                assertInstanceOf(MydataResult.Success.class, result).value());
    }

    @Test
    void failureCarriesFailureAndReportsFailure() {
        MydataFailure failure = new MydataHttpFailure(
                new MydataResponse(500, Map.of(), new byte[0]), "down");

        MydataResult<String> result = MydataResult.failure(failure);

        assertFalse(result.isSuccess());
        assertSame(failure,
                assertInstanceOf(MydataResult.Failure.class, result).failure());
    }

    @Test
    void factoriesRejectNull() {
        assertThrows(NullPointerException.class, () -> MydataResult.success(null));
        assertThrows(NullPointerException.class, () -> MydataResult.failure(null));
        assertThrows(NullPointerException.class,
                () -> new MydataResult.Success<>(null));
        assertThrows(NullPointerException.class,
                () -> new MydataResult.Failure<>(null));
    }
}
