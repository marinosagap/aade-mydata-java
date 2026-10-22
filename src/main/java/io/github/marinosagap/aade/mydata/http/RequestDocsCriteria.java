package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Query criteria for {@code RequestDocs} and {@code RequestTransmittedDocs}.
 *
 * <p>The record is immutable. The builder validates optional values and the
 * canonical constructor validates direct record construction as well.</p>
 *
 * @param mark              the starting invoice mark, required and non-negative
 * @param entityVatNumber   the entity VAT number, or {@code null}
 * @param dateFrom          the first issue date, or {@code null}
 * @param dateTo            the last issue date, or {@code null}
 * @param receiverVatNumber the receiver VAT number, or {@code null}
 * @param invoiceType       the invoice type, sent as {@code invType}, or
 *                          {@code null}
 * @param maxMark           the maximum invoice mark, or {@code null}
 * @param continuationToken the paging cursor, or {@code null}
 */
public record RequestDocsCriteria(
        long mark,
        String entityVatNumber,
        LocalDate dateFrom,
        LocalDate dateTo,
        String receiverVatNumber,
        InvoiceType invoiceType,
        Long maxMark,
        ContinuationToken continuationToken) {

    /**
     * Validates the criteria.
     *
     * @throws IllegalArgumentException if a mark is negative, a VAT number is
     *                                  blank or the date range is reversed
     */
    public RequestDocsCriteria {
        if (mark < 0) {
            throw new IllegalArgumentException("mark must not be negative");
        }
        if (maxMark != null && maxMark < 0) {
            throw new IllegalArgumentException("maxMark must not be negative");
        }
        entityVatNumber = CriteriaSupport.optionalText(
                entityVatNumber, "entityVatNumber");
        receiverVatNumber = CriteriaSupport.optionalText(
                receiverVatNumber, "receiverVatNumber");
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("dateFrom must not be after dateTo");
        }
    }

    /**
     * Creates a builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Applies these criteria to a request.
     *
     * @param request the request to extend
     * @return a request with the non-null criteria as query parameters
     */
    MydataRequest applyTo(MydataRequest request) {
        Objects.requireNonNull(request, "request");
        MydataRequest result = request.withQuery("mark", Long.toString(mark));
        if (entityVatNumber != null) {
            result = result.withQuery("entityVatNumber", entityVatNumber);
        }
        if (dateFrom != null) {
            result = result.withQuery("dateFrom", CriteriaSupport.formatDate(dateFrom));
        }
        if (dateTo != null) {
            result = result.withQuery("dateTo", CriteriaSupport.formatDate(dateTo));
        }
        if (receiverVatNumber != null) {
            result = result.withQuery("receiverVatNumber", receiverVatNumber);
        }
        if (invoiceType != null) {
            result = result.withQuery("invType", invoiceType.code());
        }
        if (maxMark != null) {
            result = result.withQuery("maxMark", Long.toString(maxMark));
        }
        return CriteriaSupport.withContinuationToken(result, continuationToken);
    }

    /**
     * A builder for {@link RequestDocsCriteria}.
     */
    public static final class Builder {

        private Long mark;
        private String entityVatNumber;
        private LocalDate dateFrom;
        private LocalDate dateTo;
        private String receiverVatNumber;
        private InvoiceType invoiceType;
        private Long maxMark;
        private ContinuationToken continuationToken;

        private Builder() {
        }

        /**
         * Sets the required starting mark.
         *
         * @param mark the mark
         * @return this builder
         */
        public Builder mark(long mark) {
            this.mark = mark;
            return this;
        }

        /**
         * Sets the entity VAT number.
         *
         * @param entityVatNumber the VAT number, or {@code null}
         * @return this builder
         */
        public Builder entityVatNumber(String entityVatNumber) {
            this.entityVatNumber = entityVatNumber;
            return this;
        }

        /**
         * Sets the first issue date.
         *
         * @param dateFrom the date, or {@code null}
         * @return this builder
         */
        public Builder dateFrom(LocalDate dateFrom) {
            this.dateFrom = dateFrom;
            return this;
        }

        /**
         * Sets the last issue date.
         *
         * @param dateTo the date, or {@code null}
         * @return this builder
         */
        public Builder dateTo(LocalDate dateTo) {
            this.dateTo = dateTo;
            return this;
        }

        /**
         * Sets the receiver VAT number.
         *
         * @param receiverVatNumber the VAT number, or {@code null}
         * @return this builder
         */
        public Builder receiverVatNumber(String receiverVatNumber) {
            this.receiverVatNumber = receiverVatNumber;
            return this;
        }

        /**
         * Sets the invoice type.
         *
         * @param invoiceType the type, or {@code null}
         * @return this builder
         */
        public Builder invoiceType(InvoiceType invoiceType) {
            this.invoiceType = invoiceType;
            return this;
        }

        /**
         * Sets the maximum mark.
         *
         * @param maxMark the mark, or {@code null}
         * @return this builder
         */
        public Builder maxMark(Long maxMark) {
            this.maxMark = maxMark;
            return this;
        }

        /**
         * Sets the continuation token.
         *
         * @param continuationToken the token, or {@code null}
         * @return this builder
         */
        public Builder continuationToken(ContinuationToken continuationToken) {
            this.continuationToken = continuationToken;
            return this;
        }

        /**
         * Builds the criteria.
         *
         * @return the criteria
         * @throws IllegalArgumentException if the mark was not set
         */
        public RequestDocsCriteria build() {
            if (mark == null) {
                throw new IllegalArgumentException("mark is required");
            }
            return new RequestDocsCriteria(
                    mark, entityVatNumber, dateFrom, dateTo,
                    receiverVatNumber, invoiceType, maxMark, continuationToken);
        }
    }
}
