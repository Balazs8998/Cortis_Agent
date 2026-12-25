package dev.rehm.lingua.core.dto.request;

public record WebSearchRequest(
        String query,
        int limit
) {
}
