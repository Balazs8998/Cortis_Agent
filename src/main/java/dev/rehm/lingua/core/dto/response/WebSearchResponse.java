package dev.rehm.lingua.core.dto.response;

import java.util.List;

public record WebSearchResponse(
        String query,
        List<WebSearchResult> results
) {}