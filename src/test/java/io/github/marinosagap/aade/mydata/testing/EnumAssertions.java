package io.github.marinosagap.aade.mydata.testing;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class EnumAssertions {

    private EnumAssertions() {
    }

    public static List<Object> codes(Class<? extends Enum<?>> type) {
        Method code;
        try {
            code = type.getMethod("code");
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(type.getSimpleName() + " has no code()", e);
        }
        return Arrays.stream(type.getEnumConstants()).map(c -> {
            try {
                return code.invoke(c);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }).toList();
    }

    public static void assertCodes(Class<? extends Enum<?>> type, Object... expected) {
        assertEquals(List.of(expected), codes(type), type.getSimpleName() + " codes");
    }
}
