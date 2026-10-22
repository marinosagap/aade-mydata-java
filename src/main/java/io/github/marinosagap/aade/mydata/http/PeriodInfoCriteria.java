package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Query criteria for {@code RequestVatInfo} and {@code RequestE3Info}.
 *
 * <p>Both dates are required. Grouping per day excludes continuation-token
 * paging, which AADE only supports for ungrouped results.</p>
 *
 * @param dateFrom          the first issue date, required
 * @param dateTo            the last issue date, required
 * @param entityVatNumber   the entity VAT number, or {@code null}
 * @param groupedPerDay     whether AADE groups the rows per day
 * @param continuationToken the paging cursor, or {@code null}
 */
public record PeriodInfoCriteria(
        LocalDate dateFrom,
        LocalDate dateTo,
        String entityVatNumber,
        boolean groupedPerDay,
        ContinuationToken continuationToken) {

    /**
     * Validates the criteria.
     *
     * @throws NullPointerException     if a date is {@code null}
     * @throws IllegalArgumentException if the date range is reversed, the VAT
     *                                  number is blank or a token is combined
     *                                  with grouped results
     */
    public PeriodInfoCriteria {
        Objects.requireNonNull(dateFrom, "dateFrom");
        Objects.requireNonNull(dateTo, "dateTo");
        if (dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("dateFrom must not be after dateTo");
        }
        entityVatNumber = CriteriaSupport.optionalText(
                entityVatNumber, "entityVatNumber");
        if (groupedPerDay && continuationToken != null) {
            throw new IllegalArgumentException(
                    "continuationToken is not supported when groupedPerDay is true");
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
     * @return a request with the criteria as query parameters
     */
    MydataRequest applyTo(MydataRequest request) {
        Objects.requireNonNull(request, "request");
        MydataRequest result = request
                .withQuery("dateFrom", CriteriaSupport.formatDate(dateFrom))
                .withQuery("dateTo", CriteriaSupport.formatDate(dateTo));
        if (entityVatNumber != null) {
            result = result.withQuery("entityVatNumber", entityVatNumber);
        }
        result = result.withQuery("GroupedPerDay", Boolean.toString(groupedPerDay));
        return CriteriaSupport.withContinuationToken(result, continuationToken);
    }

    /**
     * A builder for {@link PeriodInfoCriteria}.
     */
    public static final class Builder {

        private LocalDate dateFrom;
        private LocalDate dateTo;
        private String entityVatNumber;
        private boolean groupedPerDay;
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
         * Sets whether AADE groups rows per day.
         *
         * @param groupedPerDay the grouping flag
         * @return this builder
         */
        public Builder groupedPerDay(boolean groupedPerDay) {
            this.groupedPerDay = groupedPerDay;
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
        public PeriodInfoCriteria build() {
            Objects.requireNonNull(dateFrom, "dateFrom");
            Objects.requireNonNull(dateTo, "dateTo");
            return new PeriodInfoCriteria(
                    dateFrom, dateTo, entityVatNumber,
                    groupedPerDay, continuationToken);
        }
    }
}
