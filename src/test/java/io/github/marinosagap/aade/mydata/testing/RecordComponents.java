package io.github.marinosagap.aade.mydata.testing;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class RecordComponents {

    private RecordComponents() {
    }

    public static List<String> names(Class<?> recordType) {
        return Arrays.stream(recordType.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();
    }

    public static void assertNames(Class<?> recordType, String... expected) {
        assertEquals(List.of(expected), names(recordType), recordType.getSimpleName() + " components");
    }
}
