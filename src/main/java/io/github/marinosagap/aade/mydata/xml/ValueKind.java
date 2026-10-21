package io.github.marinosagap.aade.mydata.xml;

/**
 * The kinds of value a record component can hold.
 *
 * <p>The kind drives both serialization and deserialization: it decides how a
 * value is written as XML text and how XML text is read back into the
 * component.</p>
 */
enum ValueKind {

    /** A {@link String} value. */
    STRING,
    /** A {@link java.math.BigDecimal} value. */
    BIG_DECIMAL,
    /** An {@link Integer} value. */
    INTEGER,
    /** A {@link Long} value. */
    LONG,
    /** A {@link Boolean} value. */
    BOOLEAN,
    /** A {@link java.time.LocalDate} value. */
    LOCAL_DATE,
    /** A {@link java.time.LocalTime} value. */
    LOCAL_TIME,
    /** A {@link java.time.LocalDateTime} value. */
    LOCAL_DATE_TIME,
    /** An enumeration value, written with its AADE code. */
    ENUM,
    /** A nested model record. */
    RECORD,
    /** A party, either the issuer or the counterpart. */
    PARTY
}
