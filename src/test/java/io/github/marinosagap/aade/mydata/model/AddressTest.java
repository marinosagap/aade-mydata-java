package io.github.marinosagap.aade.mydata.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AddressTest {

    static String[] names(Class<?> type) {
        return Arrays.stream(type.getRecordComponents())
                .map(RecordComponent::getName)
                .toArray(String[]::new);
    }

    static Class<?>[] types(Class<?> type) {
        return Arrays.stream(type.getRecordComponents())
                .map(RecordComponent::getType)
                .toArray(Class<?>[]::new);
    }

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(
                new String[]{"street", "number", "postalCode", "city"},
                names(Address.class));
    }

    @Test
    void constructsAndCompares() {
        var a = new Address("Ermou", "1", "10563", "Athens");
        assertEquals("Athens", a.city());
        assertEquals(a, new Address("Ermou", "1", "10563", "Athens"));
    }

    @Test
    void permitsNullOptionals() {
        var a = new Address(null, null, null, null);
        assertDoesNotThrow(a::hashCode);
    }
}
