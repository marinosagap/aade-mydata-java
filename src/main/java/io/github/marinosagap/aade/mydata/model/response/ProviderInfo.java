package io.github.marinosagap.aade.mydata.model.response;

import java.util.List;

/**
 * One receiving provider ({@code ProviderInfo}).
 *
 * <p>{@code VATNumber} keeps the XSD capitalisation.</p>
 *
 * @param VATNumber the provider VAT numbers, or {@code null} when omitted
 */
public record ProviderInfo(List<String> VATNumber) {

    public ProviderInfo {
        VATNumber = VATNumber == null ? null : List.copyOf(VATNumber);
    }
}
