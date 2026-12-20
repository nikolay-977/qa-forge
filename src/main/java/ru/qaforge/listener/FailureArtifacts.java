package ru.qaforge.listener;

import ru.qaforge.api.ApiExchange;

import java.nio.file.Path;
import java.util.List;

public record FailureArtifacts(
        String url,
        byte[] screenshot,
        Path videoPath,
        Path tracePath,
        List<ApiExchange> apiExchanges,
        List<String> sqlQueries) {

    public FailureArtifacts {
        apiExchanges = apiExchanges == null ? List.of() : List.copyOf(apiExchanges);
        sqlQueries = sqlQueries == null ? List.of() : List.copyOf(sqlQueries);
    }

    public static FailureArtifacts empty() {
        return new FailureArtifacts(null, null, null, null, List.of(), List.of());
    }

    public static FailureArtifacts apiOnly(List<ApiExchange> exchanges) {
        return new FailureArtifacts(null, null, null, null, exchanges, List.of());
    }

    public static FailureArtifacts apiAndSql(List<ApiExchange> exchanges, List<String> sqlQueries) {
        return new FailureArtifacts(null, null, null, null, exchanges, sqlQueries);
    }
}
