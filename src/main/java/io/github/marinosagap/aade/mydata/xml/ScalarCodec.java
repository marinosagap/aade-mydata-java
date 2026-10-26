package io.github.marinosagap.aade.mydata.xml;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Conversion between the scalar model values and their XML text.
 *
 * <p>The formats follow the AADE schemas: decimals keep their scale and never
 * use scientific notation, and dates and times use the ISO formatters, which
 * always write the seconds of a time.</p>
 *
 * <p>Reading is more tolerant than writing. AADE serialises some {@code xs:time}
 * values with a UTC designator, such as {@code 06:50:00.0000000Z}, even though
 * the model holds a {@link LocalTime}. The offset is accepted and discarded, so
 * the wall-clock digits AADE wrote are preserved; it is never converted to
 * another zone.</p>
 */
final class ScalarCodec {

    private ScalarCodec() {
    }

    /**
     * Tells whether a type is written as plain XML text.
     *
     * @param type the type
     * @return {@code true} for the scalar types
     * @throws NullPointerException if {@code type} is {@code null}
     */
    static boolean isScalar(Class<?> type) {
        Objects.requireNonNull(type, "type");
        return String.class.equals(type)
                || BigDecimal.class.equals(type)
                || Integer.class.equals(type)
                || Long.class.equals(type)
                || Boolean.class.equals(type)
                || LocalDate.class.equals(type)
                || LocalTime.class.equals(type)
                || LocalDateTime.class.equals(type)
                || type.isEnum();
    }

    /**
     * Formats a scalar value as XML text.
     *
     * @param value the value
     * @return the XML text
     * @throws NullPointerException     if {@code value} is {@code null}
     * @throws IllegalArgumentException if the value is not a scalar
     */
    static String format(Object value) {
        Objects.requireNonNull(value, "value");
        if (value instanceof String text) {
            return text;
        }
        if (value instanceof BigDecimal number) {
            return number.toPlainString();
        }
        if (value instanceof Integer number) {
            return number.toString();
        }
        if (value instanceof Long number) {
            return number.toString();
        }
        if (value instanceof Boolean flag) {
            return flag ? "true" : "false";
        }
        if (value instanceof LocalDate date) {
            return DateTimeFormatter.ISO_LOCAL_DATE.format(date);
        }
        if (value instanceof LocalTime time) {
            return DateTimeFormatter.ISO_LOCAL_TIME.format(time);
        }
        if (value instanceof LocalDateTime dateTime) {
            return DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(dateTime);
        }
        if (value.getClass().isEnum()) {
            return String.valueOf(ModelIntrospector.enumCode(value));
        }
        throw new IllegalArgumentException(
                "Unsupported value type: " + value.getClass().getName());
    }

    /**
     * Parses XML text into a scalar value.
     *
     * @param targetType the expected type
     * @param text       the XML text
     * @return the parsed value
     * @throws NullPointerException     if either argument is {@code null}
     * @throws IllegalArgumentException if the type is not a scalar or the text
     *                                  cannot be read as that type
     */
    static Object parse(Class<?> targetType, String text) {
        Objects.requireNonNull(targetType, "targetType");
        Objects.requireNonNull(text, "text");
        if (String.class.equals(targetType)) {
            return text;
        }
        if (BigDecimal.class.equals(targetType)) {
            return new BigDecimal(text);
        }
        if (Integer.class.equals(targetType)) {
            return Integer.valueOf(text);
        }
        if (Long.class.equals(targetType)) {
            return Long.valueOf(text);
        }
        if (Boolean.class.equals(targetType)) {
            return parseBoolean(text);
        }
        if (LocalDate.class.equals(targetType)) {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
        }
        if (LocalTime.class.equals(targetType)) {
            return LocalTime.parse(text, DateTimeFormatter.ISO_TIME);
        }
        if (LocalDateTime.class.equals(targetType)) {
            return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        if (targetType.isEnum()) {
            return ModelIntrospector.parseEnum(targetType, text);
        }
        throw new IllegalArgumentException(
                "Unsupported target type: " + targetType.getName());
    }

    private static Boolean parseBoolean(String text) {
        return switch (text) {
            case "true", "1" -> Boolean.TRUE;
            case "false", "0" -> Boolean.FALSE;
            default -> throw new IllegalArgumentException("Unsupported boolean value: " + text);
        };
    }
}
