package ru.playwright.factory.listener;

import ru.playwright.factory.api.ApiExchange;

import java.nio.file.Path;
import java.util.List;

public record FailureArtifacts(
        String url,
        byte[] screenshot,
        Path videoPath,
        Path tracePath,
        List<ApiExchange> apiExchanges) {

    public FailureArtifacts {
        apiExchanges = apiExchanges == null ? List.of() : List.copyOf(apiExchanges);
    }

    public static FailureArtifacts empty() {
        return new FailureArtifacts(null, null, null, null, List.of());
    }

    public static FailureArtifacts apiOnly(List<ApiExchange> exchanges) {
        return new FailureArtifacts(null, null, null, null, exchanges);
    }
}
