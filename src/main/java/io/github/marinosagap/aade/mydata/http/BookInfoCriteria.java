package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Query criteria for {@code RequestMyIncome} and {@code RequestMyExpenses}.
 *
 * <p>Both dates are required. The remaining values are optional and are
 * omitted from the query when {@code null}. AADE returns summary rows rather
 * than documents, so there is no mark parameter.</p>
 *
 * @param dateFrom          the first issue date, required
 * @param dateTo            the last issue date, required
 * @param counterVatNumber  the counterparty VAT number, or {@code null}
 * @param entityVatNumber   the entity VAT number, or {@code null}
 * @param invoiceType       the invoice type, sent as {@code invType}, or
 *                          {@code null}
 * @param continuationToken the paging cursor, or {@code null}
 */
public record BookInfoCriteria(
        LocalDate dateFrom,
        LocalDate dateTo,
        String counterVatNumber,
        String entityVatNumber,
        InvoiceType invoiceType,
        ContinuationToken continuationToken) {

    /**
     * Validates the criteria.
     *
     * @throws NullPointerException     if a date is {@code null}
     * @throws IllegalArgumentException if the date range is reversed or a VAT
     *                                  number is blank
     */
    public BookInfoCriteria {
        Objects.requireNonNull(dateFrom, "dateFrom");
        Objects.requireNonNull(dateTo, "dateTo");
        if (dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("dateFrom must not be after dateTo");
        }
        counterVatNumber = CriteriaSupport.optionalText(
                counterVatNumber, "counterVatNumber");
        entityVatNumber = CriteriaSupport.optionalText(
                entityVatNumber, "entityVatNumber");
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
        MydataRequest result = request
                .withQuery("dateFrom", CriteriaSupport.formatDate(dateFrom))
                .withQuery("dateTo", CriteriaSupport.formatDate(dateTo));
        if (counterVatNumber != null) {
            result = result.withQuery("counterVatNumber", counterVatNumber);
        }
        if (entityVatNumber != null) {
            result = result.withQuery("entityVatNumber", entityVatNumber);
        }
        if (invoiceType != null) {
            result = result.withQuery("invType", invoiceType.code());
        }
        return CriteriaSupport.withContinuationToken(result, continuationToken);
    }

    /**
     * A builder for {@link BookInfoCriteria}.
     */
    public static final class Builder {

        private LocalDate dateFrom;
        private LocalDate dateTo;
        private String counterVatNumber;
        private String entityVatNumber;
        private InvoiceType invoiceType;
        private ContinuationToken continuationToken;

        private Builder() {
        }

        /**
         * Sets the first issue date.
         *
         * @param dateFrom the date
         * @return this builder
         */
        public Builder dateFrom(LocalDate dateFrom) {
            this.dateFrom = dateFrom;
            return this;
        }

        /**
         * Sets the last issue date.
         *
         * @param dateTo the date
         * @return this builder
         */
        public Builder dateTo(LocalDate dateTo) {
            this.dateTo = dateTo;
            return this;
        }

        /**
         * Sets the counterparty VAT number.
         *
         * @param counterVatNumber the VAT number, or {@code null}
         * @return this builder
         */
        public Builder counterVatNumber(String counterVatNumber) {
            this.counterVatNumber = counterVatNumber;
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
         * Sets the invoice type.
         *
         * @param invoiceType the invoice type, or {@code null}
         * @return this builder
         */
        public Builder invoiceType(InvoiceType invoiceType) {
            this.invoiceType = invoiceType;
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
         * @throws NullPointerException if a date was not set
         */
        public BookInfoCriteria build() {
            return new BookInfoCriteria(dateFrom, dateTo, counterVatNumber,
                    entityVatNumber, invoiceType, continuationToken);
        }
    }
}
