package dev.rehm.lingua.searxng.dto;

import java.util.List;

public record SearxngResponse(
        String query,
        List<SearxngResult> results
) {
}
