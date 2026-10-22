package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.AadeBookInvoice;
import io.github.marinosagap.aade.mydata.model.Address;
import io.github.marinosagap.aade.mydata.model.Counterpart;
import io.github.marinosagap.aade.mydata.model.ECRToken;
import io.github.marinosagap.aade.mydata.model.InvoiceDetails;
import io.github.marinosagap.aade.mydata.model.InvoiceHeader;
import io.github.marinosagap.aade.mydata.model.InvoicePaymentMethod;
import io.github.marinosagap.aade.mydata.model.InvoiceSummary;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.Issuer;
import io.github.marinosagap.aade.mydata.model.OtherDeliveryNoteHeader;
import io.github.marinosagap.aade.mydata.model.PaymentMethodDetail;
import io.github.marinosagap.aade.mydata.model.PaymentMethods;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.ProvidersSignature;
import io.github.marinosagap.aade.mydata.model.Ship;
import io.github.marinosagap.aade.mydata.model.TaxTotals;
import io.github.marinosagap.aade.mydata.model.TaxesTotals;
import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceExpensesClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceExpensesClassificationDetail;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassificationDetail;
import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;
import io.github.marinosagap.aade.mydata.model.enums.TaxType;
import io.github.marinosagap.aade.mydata.model.enums.TransmissionFailure;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuilderRoundTripTest {

    @Test
    void completeInvoiceBuilderValidatesAndRoundTrips() {
        Address issuerAddress = Address.builder()
                .street("Ερμού").number("10").postalCode("10563").city("Αθήνα")
                .build();
        Address counterpartAddress = Address.builder()
                .street("Τσιμισκή").number("25").postalCode("54624").city("Θεσσαλονίκη")
                .build();
        Issuer issuer = Issuer.builder()
                .vatNumber("123456789").country(CountryCode.GR).branch(0)
                .name("Πωλητής Ανώνυμη Εταιρεία").address(issuerAddress)
                .documentIdNo("ΑΔΤ-123456").supplyAccountNo("ΠΑΡ-987654")
                .countryDocumentId(CountryCode.GR).build();
        Counterpart counterpart = Counterpart.builder()
                .vatNumber("987654321").country(CountryCode.GR).branch(1)
                .name("Πελάτης Ανώνυμη Εταιρεία").address(counterpartAddress)
                .documentIdNo("ΑΔΤ-654321").supplyAccountNo("ΠΑΡ-123456")
                .countryDocumentId(CountryCode.GR).build();

        Address loadingAddress = Address.builder()
                .street("Ακτή Μιαούλη").number("1").postalCode("18535").city("Πειραιάς")
                .build();
        Address deliveryAddress = Address.builder()
                .street("Λεωφόρος 62").number("3").postalCode("71307").city("Ηράκλειο")
                .build();
        OtherDeliveryNoteHeader delivery = OtherDeliveryNoteHeader.builder()
                .loadingAddress(loadingAddress).deliveryAddress(deliveryAddress)
                .startShippingBranch(0).completeShippingBranch(1).build();
        InvoiceHeader header = InvoiceHeader.builder()
                .series("ΤΙΜ-Α").aa("42").issueDate(LocalDate.of(2026, 10, 19))
                .invoiceType(InvoiceType.SALE_INVOICE)
                .movePurpose(MovePurpose.SALE)
                .otherDeliveryNoteHeader(delivery)
                .isDeliveryNote(true)
                .build();

        IncomeClassification income = IncomeClassification.builder()
                .classificationType(IncomeClassificationType.E3_561_001)
                .classificationCategory(IncomeClassificationCategory.CATEGORY_1_1)
                .amount(new BigDecimal("100.00")).id(1).build();
        ExpenseClassification expense = ExpenseClassification.builder()
                .classificationType(ExpenseClassificationType.E3_101)
                .classificationCategory(ExpenseClassificationCategory.CATEGORY_2_1)
                .amount(new BigDecimal("50.00")).vatAmount(new BigDecimal("12.00"))
                .vatCategory(VatCategory.STANDARD_24).id(1).build();
        Ship ship = Ship.builder()
                .applicationId("APP-2026-1").applicationDate(LocalDate.of(2026, 10, 18))
                .doy("ΔΟΥ Πειραιά").shipId("ΠΛΟΙΟ-Α").build();
        InvoiceDetails firstLine = InvoiceDetails.builder()
                .lineNumber(1).itemDescr("Υπηρεσία λογισμικού")
                .quantity(BigDecimal.ONE).netValue(new BigDecimal("100.00"))
                .vatCategory(VatCategory.STANDARD_24).vatAmount(new BigDecimal("24.00"))
                .dienergia(ship).movePurposeLine(MovePurpose.SALE)
                .addIncomeClassification(income).addExpenseClassification(expense)
                .build();
        InvoiceDetails secondLine = InvoiceDetails.builder()
                .lineNumber(2).itemDescr("Υπηρεσία υποστήριξης")
                .quantity(BigDecimal.ONE).netValue(new BigDecimal("50.00"))
                .vatCategory(VatCategory.STANDARD_24).vatAmount(new BigDecimal("12.00"))
                .build();
        InvoiceSummary summary = InvoiceSummary.builder()
                .totalNetValue(new BigDecimal("150.00"))
                .totalVatAmount(new BigDecimal("36.00"))
                .totalWithheldAmount(BigDecimal.ZERO)
                .totalFeesAmount(BigDecimal.ZERO)
                .totalStampDutyAmount(BigDecimal.ZERO)
                .totalOtherTaxesAmount(BigDecimal.ZERO)
                .totalDeductionsAmount(BigDecimal.ZERO)
                .totalGrossValue(new BigDecimal("186.00"))
                .addIncomeClassification(income).addExpenseClassification(expense)
                .build();
        TaxTotals tax = TaxTotals.builder()
                .taxType(TaxType.WITHHELD_TAX).taxCategory(1)
                .underlyingValue(new BigDecimal("100.00"))
                .taxAmount(new BigDecimal("0.10")).id(1).build();
        TaxesTotals taxes = TaxesTotals.builder().addTax(tax).build();

        ProvidersSignature providersSignature = ProvidersSignature.builder()
                .signingAuthor("Σύνταξη").signature("Signature")
                .endToEndReferenceId("reference-1").build();
        ECRToken ecrToken = ECRToken.builder()
                .signingAuthor("Σύνταξη").sessionNumber("sess01").build();
        PaymentMethodDetail paymentDetail = PaymentMethodDetail.builder()
                .type(PaymentMethodType.CASH).amount(new BigDecimal("186.00"))
                .paymentMethodInfo("Πληρωμή στα ταμεία")
                .transactionId("transaction-1").tid("terminal-1")
                .providersSignature(providersSignature).ecrToken(ecrToken).build();
        PaymentMethods paymentMethods = PaymentMethods.builder()
                .addPaymentMethodDetail(paymentDetail).build();

        AadeBookInvoice invoice = AadeBookInvoice.builder()
                .uid("UID-2026-0001").mark(4000000000001L)
                .cancelledByMark(4000000000002L).authenticationCode("authcode-0001")
                .transmissionFailure(TransmissionFailure.MYDATA_CONNECTION_FAILURE)
                .issuer(issuer).counterpart(counterpart).invoiceHeader(header)
                .paymentMethods(paymentMethods)
                .addInvoiceDetail(firstLine).addInvoiceDetail(secondLine)
                .taxesTotals(taxes).invoiceSummary(summary)
                .qrCodeUrl("https://example.gr/qr/UID-2026-0001")
                .downloadingInvoiceUrl("https://example.gr/invoice/UID-2026-0001.pdf")
                .build();
        InvoicesDoc document = InvoicesDoc.builder().addInvoice(invoice).build();

        byte[] xml = MydataXml.toValidatedBytes(document);

        assertEquals(document, MydataXml.fromBytes(InvoicesDoc.class, xml));
    }

    @Test
    void incomeClassificationsDocBuilderValidatesAndRoundTrips() {
        IncomeClassification row = IncomeClassification.builder()
                .classificationType(IncomeClassificationType.E3_561_001)
                .classificationCategory(IncomeClassificationCategory.CATEGORY_1_1)
                .amount(new BigDecimal("100.00")).id(1).build();
        InvoiceIncomeClassificationDetail detail =
                InvoiceIncomeClassificationDetail.builder()
                        .lineNumber(1)
                        .addIncomeClassificationDetailData(row)
                        .build();
        InvoiceIncomeClassification classification =
                InvoiceIncomeClassification.builder()
                        .invoiceMark(100L).entityVatNumber("123456789")
                        .addInvoicesIncomeClassificationDetail(detail)
                        .build();
        IncomeClassificationsDoc document = IncomeClassificationsDoc.builder()
                .addIncomeInvoiceClassification(classification).build();

        byte[] xml = MydataXml.toValidatedBytes(document);

        assertEquals(document, MydataXml.fromBytes(IncomeClassificationsDoc.class, xml));
    }

    @Test
    void expensesClassificationsDocBuilderValidatesAndRoundTrips() {
        ExpenseClassification row = ExpenseClassification.builder()
                .classificationType(ExpenseClassificationType.E3_101)
                .classificationCategory(ExpenseClassificationCategory.CATEGORY_2_1)
                .amount(new BigDecimal("50.00")).vatAmount(new BigDecimal("12.00"))
                .vatCategory(VatCategory.STANDARD_24).id(1).build();
        InvoiceExpensesClassificationDetail detail =
                InvoiceExpensesClassificationDetail.builder()
                        .lineNumber(1)
                        .addExpensesClassificationDetailData(row)
                        .build();
        InvoiceExpensesClassification classification =
                InvoiceExpensesClassification.builder()
                        .invoiceMark(100L).entityVatNumber("123456789")
                        .addInvoicesExpensesClassificationDetail(detail)
                        .classificationPostMode(1)
                        .build();
        ExpensesClassificationsDoc document = ExpensesClassificationsDoc.builder()
                .addExpensesInvoiceClassification(classification).build();

        byte[] xml = MydataXml.toValidatedBytes(document);

        assertEquals(document, MydataXml.fromBytes(ExpensesClassificationsDoc.class, xml));
    }

    @Test
    void paymentMethodsDocBuilderValidatesAndRoundTrips() {
        PaymentMethodDetail detail = PaymentMethodDetail.builder()
                .type(PaymentMethodType.CASH).amount(new BigDecimal("100.00"))
                .paymentMethodInfo("Πληρωμή στα ταμεία")
                .transactionId("transaction-1").tid("terminal-1")
                .providersSignature(ProvidersSignature.builder()
                        .signingAuthor("Σύνταξη").signature("Signature")
                        .endToEndReferenceId("reference-1").build())
                .ecrToken(ECRToken.builder()
                        .signingAuthor("Σύνταξη").sessionNumber("sess01").build())
                .build();
        InvoicePaymentMethod paymentMethod = InvoicePaymentMethod.builder()
                .invoiceMark(100L).entityVatNumber("123456789")
                .addPaymentMethodDetail(detail).build();
        PaymentMethodsDoc document = PaymentMethodsDoc.builder()
                .addPaymentMethod(paymentMethod).build();

        byte[] xml = MydataXml.toValidatedBytes(document);

        assertEquals(document, MydataXml.fromBytes(PaymentMethodsDoc.class, xml));
    }
}