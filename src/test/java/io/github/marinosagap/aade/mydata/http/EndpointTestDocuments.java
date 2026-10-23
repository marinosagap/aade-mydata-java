package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.sun.net.httpserver.HttpExchange;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.request.BookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedE3Info;
import io.github.marinosagap.aade.mydata.model.request.RequestedVatInfo;
import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseError;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;
import io.github.marinosagap.aade.mydata.xml.MydataXml;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Shared fixtures for endpoint tests.
 *
 * <p>The XML is produced by the production codec, so a fixture cannot drift
 * from the parser it is meant to exercise.</p>
 */
final class EndpointTestDocuments {

    static final ResponseDoc SUCCESS_RESPONSE = new ResponseDoc(List.of(
            new AadeResponse(1, "uid-1", 100L, null, null, null, "auth-1",
                    null, null, null, null, ResponseStatusCode.SUCCESS)));

    static final ResponseDoc ERROR_RESPONSE = new ResponseDoc(List.of(
            new AadeResponse(1, null, null, null, null, null, null,
                    null, null, null,
                    new ResponseErrors(List.of(
                            new ResponseError("Invalid invoice", "201"))),
                    ResponseStatusCode.VALIDATION_ERROR)));

    static final String SUCCESS_XML = MydataXml.toXml(SUCCESS_RESPONSE);
    static final String ERROR_XML = MydataXml.toXml(ERROR_RESPONSE);

    static final InvoicesDoc INVOICES = new InvoicesDoc(null);
    static final IncomeClassificationsDoc INCOME =
            new IncomeClassificationsDoc(null);
    static final ExpensesClassificationsDoc EXPENSES =
            new ExpensesClassificationsDoc(null);
    static final PaymentMethodsDoc PAYMENTS = new PaymentMethodsDoc(null);

    static final RequestedDoc REQUESTED_DOC =
            new RequestedDoc(null, null, null, null, null, null);
    static final String REQUESTED_DOC_XML = MydataXml.toXml(REQUESTED_DOC);

    static final RequestedVatInfo VAT_INFO = new RequestedVatInfo(null, null);
    static final String VAT_INFO_XML = MydataXml.toXml(VAT_INFO);

    static final BookInfo BOOK_INFO = new BookInfo(
            "123456789", "19/10/2026", "11.1", true, "1",
            new BigDecimal("100.00"), new BigDecimal("24.00"),
            new BigDecimal("1.00"), new BigDecimal("2.00"),
            new BigDecimal("3.00"), new BigDecimal("4.00"),
            new BigDecimal("5.00"), new BigDecimal("6.00"),
            new BigDecimal("124.00"), 2, "100", "200");
    static final RequestedBookInfo BOOK_INFO_DOCUMENT = new RequestedBookInfo(
            null, List.of(BOOK_INFO));
    static final String BOOK_INFO_XML = MydataXml.toXml(BOOK_INFO_DOCUMENT);

    static final RequestedE3Info E3_INFO = new RequestedE3Info(null, null);
    static final String E3_INFO_XML = MydataXml.toXml(E3_INFO);

    private EndpointTestDocuments() {
    }

    static String wcfString(String xml) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?><string"
                + " xmlns=\"http://schemas.microsoft.com/2003/10/Serialization/\">"
                + xml.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                + "</string>";
    }

    static void respond(HttpExchange exchange, int status, String body)
            throws IOException {
        byte[] bytes = body.getBytes(UTF_8);
        if (bytes.length == 0) {
            exchange.sendResponseHeaders(status, -1);
        } else {
            exchange.getResponseHeaders().add(
                    "content-type", "text/xml; charset=UTF-8");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }
}
