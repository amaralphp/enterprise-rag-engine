package com.enterpriserag.infrastructure.adapter.rest.dto;

import java.time.Instant;
import java.util.List;

public record SearchResponse(
        String answer,
        List<SearchResultItem> results,
        LLMResponseMetadata metadata,
        Instant timestamp
) {
    public record SearchResultItem(String content, double score, int chunkIndex) {}

    public record LLMResponseMetadata(String model, int promptTokens, int completionTokens, long latencyMs) {}

    public static SearchResponse from(
            String answer,
            List<com.enterpriserag.domain.entity.SearchResult> results,
            com.enterpriserag.application.port.output.LLMService.LLMMetadata llmMetadata
    ) {
        var resultItems = results.stream()
                .map(r -> new SearchResultItem(
                        r.chunk().content(),
                        r.score(),
                        r.chunk().index()
                ))
                .toList();

        var meta = new LLMResponseMetadata(
                llmMetadata.model(),
                llmMetadata.promptTokens(),
                llmMetadata.completionTokens(),
                llmMetadata.latencyMs()
        );

        return new SearchResponse(answer, resultItems, meta, Instant.now());
    }
}
