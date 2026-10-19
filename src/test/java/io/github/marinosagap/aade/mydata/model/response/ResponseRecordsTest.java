package io.github.marinosagap.aade.mydata.model.response;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import io.github.marinosagap.aade.mydata.testing.RecordComponents;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResponseRecordsTest {

    @Test
    void responseComponentOrder() {
        RecordComponents.assertNames(ResponseDoc.class, "response");
        RecordComponents.assertNames(AadeResponse.class,
                "index", "invoiceUid", "invoiceMark", "classificationMark", "cancellationMark",
                "paymentMethodMark", "authenticationCode", "receptionProviders", "receptionEmails",
                "qrUrl", "errors", "statusCode");
        RecordComponents.assertNames(ResponseError.class, "message", "code");
        RecordComponents.assertNames(ProviderInfo.class, "VATNumber");
        RecordComponents.assertNames(ReceptionEmails.class, "email");
        RecordComponents.assertNames(ResponseErrors.class, "error");
        RecordComponents.assertNames(ReceptionProviders.class, "ProviderInfo");
    }

    @Test
    void statusCodesMatchAade() {
        EnumAssertions.assertCodes(ResponseStatusCode.class,
                "Success", "ValidationError", "TechnicalError", "XMLSyntaxError");
        assertThrows(IllegalArgumentException.class, () -> ResponseStatusCode.fromCode("SystemError"));
    }

    @Test
    void responseListsAreGuarded() {
        assertNull(new ResponseDoc(null).response());
        assertNull(new ResponseErrors(null).error());
        assertNull(new ReceptionProviders(null).ProviderInfo());
        assertNull(new ProviderInfo(null).VATNumber());
        assertEquals(0, new ReceptionEmails(List.of()).email().size());
        assertThrows(NullPointerException.class,
                () -> new ResponseDoc(Arrays.asList((AadeResponse) null)));
        assertThrows(UnsupportedOperationException.class,
                () -> new ProviderInfo(List.of("123")).VATNumber().clear());
    }
}
