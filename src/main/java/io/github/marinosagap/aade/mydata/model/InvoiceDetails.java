package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;

import java.math.BigDecimal;

/**
 * One invoice line ({@code invoiceDetails} in the AADE XML schema).
 *
 * <p>Component order matches {@code InvoiceDetailType} in schema v2.0.2.
 * {@code TaricNo}, {@code quantity15} and {@code notVAT195} keep their
 * unconventional spelling because the component name is the XML element
 * name.</p>
 *
 * @param lineNumber                    line number
 * @param TaricNo                       tariff (TARIC) code
 * @param itemCode                      item code
 * @param itemDescr                     item description
 * @param quantity                      quantity
 * @param netValue                      net value
 * @param vatCategory                   VAT category
 * @param vatAmount                     VAT amount
 * @param vatExemptionCategory          VAT exemption category
 * @param discountOption                whether a discount applies
 * @param withheldAmount                withheld amount
 * @param stampDutyAmount               stamp duty amount
 * @param feesAmount                    fees amount
 * @param otherTaxesAmount              other taxes amount
 * @param deductionsAmount              deductions amount
 * @param lineComments                  free-text line comments
 * @param quantity15                    quantity for the 15% special regime
 * @param otherMeasurementUnitQuantity  quantity in the other unit
 * @param otherMeasurementUnitTitle     name of the other measurement unit
 * @param notVAT195                     whether the line is outside VAT article 19.5
 * @param otherMovePurposeLineTitle     free-text movement purpose for this line
 */
public record InvoiceDetails(
        Integer lineNumber,
        String TaricNo,
        String itemCode,
        String itemDescr,
        BigDecimal quantity,
        BigDecimal netValue,
        VatCategory vatCategory,
        BigDecimal vatAmount,
        VatExemptionCategory vatExemptionCategory,
        Boolean discountOption,
        BigDecimal withheldAmount,
        BigDecimal stampDutyAmount,
        BigDecimal feesAmount,
        BigDecimal otherTaxesAmount,
        BigDecimal deductionsAmount,
        String lineComments,
        BigDecimal quantity15,
        Integer otherMeasurementUnitQuantity,
        String otherMeasurementUnitTitle,
        Boolean notVAT195,
        String otherMovePurposeLineTitle) {
}
