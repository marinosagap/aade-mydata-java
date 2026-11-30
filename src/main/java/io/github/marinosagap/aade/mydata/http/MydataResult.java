package io.github.marinosagap.aade.mydata.http;

import java.util.Objects;

/**
 * The outcome of a typed myDATA endpoint call.
 *
 * <p>A result is either a {@link Success} carrying the parsed AADE document or
 * a {@link Failure} carrying one {@link MydataFailure}. The type is sealed so
 * callers can distinguish the two cases with pattern matching: {@code instanceof}
 * patterns on Java 17, or an exhaustive {@code switch} on Java 21 and later.</p>
 *
 * <p>HTTP failure statuses and AADE business errors are represented as a
 * {@code Failure}; transport failures and request serialization failures are
 * still thrown.</p>
 *
 * @param <T> the parsed response document type
 */
public sealed interface MydataResult<T>
        permits MydataResult.Success, MydataResult.Failure {

    /**
     * Creates a successful result.
     *
     * @param value the parsed response document
     * @param <T>   the response document type
     * @return a successful result
     * @throws NullPointerException if {@code value} is {@code null}
     */
    static <T> MydataResult<T> success(T value) {
        return new Success<>(value);
    }

    /**
     * Creates a failed result.
     *
     * @param failure the failure
     * @param <T>     the response document type
     * @return a failed result
     * @throws NullPointerException if {@code failure} is {@code null}
     */
    static <T> MydataResult<T> failure(MydataFailure failure) {
        return new Failure<>(failure);
    }

    /**
     * Returns whether this result is a {@link Success}.
     *
     * @return {@code true} for a success, {@code false} for a failure
     */
    default boolean isSuccess() {
        return this instanceof Success<?>;
    }

    /**
     * A successful endpoint call.
     *
     * @param value the parsed response document
     * @param <T>   the response document type
     */
    record Success<T>(T value) implements MydataResult<T> {

        /**
         * Validates the value.
         *
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Success {
            Objects.requireNonNull(value, "value");
        }
    }

    /**
     * A failed endpoint call.
     *
     * @param failure the typed failure
     * @param <T>     the response document type
     */
    record Failure<T>(MydataFailure failure) implements MydataResult<T> {

        /**
         * Validates the failure.
         *
         * @throws NullPointerException if {@code failure} is {@code null}
         */
        public Failure {
            Objects.requireNonNull(failure, "failure");
        }
    }
}
