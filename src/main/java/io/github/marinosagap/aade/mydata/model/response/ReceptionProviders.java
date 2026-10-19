package io.github.marinosagap.aade.mydata.model.response;

import java.util.List;

/**
 * Providers that received a document ({@code receptionProviders}).
 *
 * <p>{@code ProviderInfo} keeps the XSD capitalisation.</p>
 *
 * @param ProviderInfo the provider entries, or {@code null} when omitted
 */
public record ReceptionProviders(List<ProviderInfo> ProviderInfo) {

    public ReceptionProviders {
        ProviderInfo = ProviderInfo == null ? null : List.copyOf(ProviderInfo);
    }
}
