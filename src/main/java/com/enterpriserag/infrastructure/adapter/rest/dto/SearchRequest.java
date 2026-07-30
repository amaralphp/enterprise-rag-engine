package com.enterpriserag.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record SearchRequest(
        @NotBlank(message = "Query text must not be blank")
        String text,

        Map<String, String> filters,

        Integer topK
) {
    public SearchRequest {
        if (filters == null) {
            filters = Map.of();
        }
        if (topK == null || topK <= 0) {
            topK = 5;
        }
    }
}
