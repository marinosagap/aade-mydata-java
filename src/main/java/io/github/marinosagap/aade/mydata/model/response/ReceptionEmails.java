package io.github.marinosagap.aade.mydata.model.response;

import java.util.List;

/**
 * E-mail recipients that received a document ({@code receptionEmails}).
 *
 * @param email the e-mail addresses, or {@code null} when omitted
 */
public record ReceptionEmails(List<String> email) {

    public ReceptionEmails {
        email = email == null ? null : List.copyOf(email);
    }
}
