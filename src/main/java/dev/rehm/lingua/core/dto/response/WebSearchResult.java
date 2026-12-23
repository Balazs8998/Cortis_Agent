package dev.rehm.lingua.core.dto.response;

public record WebSearchResult(
        String title,
        String url,
        String snippet,
        String engine,
        Double score,
        String publishedDate
) {}