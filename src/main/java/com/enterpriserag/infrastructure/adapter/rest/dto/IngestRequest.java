package com.enterpriserag.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record IngestRequest(
        @NotBlank(message = "Document content must not be blank")
        String content,

        Map<String, String> metadata
) {
    public IngestRequest {
        if (metadata == null) {
            metadata = Map.of();
        }
    }
}
