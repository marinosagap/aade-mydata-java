package io.github.marinosagap.aade.mydata.model.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One E3 information row ({@code InvoiceE3DetailType}).
 *
 * <p>Component names keep the XSD capitalisation.</p>
 *
 * @param V_Afm            the entity VAT number
 * @param V_Mark           the invoice mark
 * @param vBook            the book identifier
 * @param IsCancelled      whether the invoice is cancelled
 * @param IssueDate        the invoice issue date and time
 * @param V_Class_Category the E3 category
 * @param V_Class_Type     the E3 type
 * @param V_Class_Value    the E3 value
 */
public record InvoiceE3Detail(
        String V_Afm,
        String V_Mark,
        String vBook,
        Boolean IsCancelled,
        LocalDateTime IssueDate,
        String V_Class_Category,
        String V_Class_Type,
        BigDecimal V_Class_Value) {
}
