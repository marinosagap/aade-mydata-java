package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Expense classification of a single invoice ({@code InvoiceExpensesClassificationType}).
 *
 * <p>{@code transactionMode} and the detail list are a schema choice, but the
 * record accepts both; validity is enforced later, when the document is built.</p>
 *
 * @param invoiceMark                            the invoice mark
 * @param classificationMark                     the existing classification mark, when amending
 * @param entityVatNumber                        the entity VAT number
 * @param transactionMode                        recipient acceptance/rejection mode
 * @param invoicesExpensesClassificationDetails  per-line classifications
 * @param classificationPostMode                 optional posting mode
 */
public record InvoiceExpensesClassification(
        Long invoiceMark,
        Long classificationMark,
        String entityVatNumber,
        TransactionMode transactionMode,
        List<InvoiceExpensesClassificationDetail> invoicesExpensesClassificationDetails,
        Integer classificationPostMode) {

    public InvoiceExpensesClassification {
        invoicesExpensesClassificationDetails = invoicesExpensesClassificationDetails == null
                ? null : List.copyOf(invoicesExpensesClassificationDetails);
    }

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link InvoiceExpensesClassification}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private Long invoiceMark;
        private Long classificationMark;
        private String entityVatNumber;
        private TransactionMode transactionMode;
        private List<InvoiceExpensesClassificationDetail> invoicesExpensesClassificationDetails;
        private Integer classificationPostMode;

        private Builder() {
        }

        public Builder invoiceMark(Long invoiceMark) {
            this.invoiceMark = invoiceMark;
            return this;
        }

        public Builder classificationMark(Long classificationMark) {
            this.classificationMark = classificationMark;
            return this;
        }

        public Builder entityVatNumber(String entityVatNumber) {
            this.entityVatNumber = entityVatNumber;
            return this;
        }

        public Builder transactionMode(TransactionMode transactionMode) {
            this.transactionMode = transactionMode;
            return this;
        }

        public Builder addInvoicesExpensesClassificationDetail(
                InvoiceExpensesClassificationDetail value) {
            Objects.requireNonNull(value, "value");
            if (invoicesExpensesClassificationDetails == null) {
                invoicesExpensesClassificationDetails = new ArrayList<>();
            }
            invoicesExpensesClassificationDetails.add(value);
            return this;
        }

        public Builder invoicesExpensesClassificationDetails(
                List<InvoiceExpensesClassificationDetail> values) {
            this.invoicesExpensesClassificationDetails =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder classificationPostMode(Integer classificationPostMode) {
            this.classificationPostMode = classificationPostMode;
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceExpensesClassification}.
         *
         * @return the invoice expense classification
         */
        public InvoiceExpensesClassification build() {
            return new InvoiceExpensesClassification(invoiceMark, classificationMark,
                    entityVatNumber, transactionMode,
                    invoicesExpensesClassificationDetails, classificationPostMode);
        }
    }
}
