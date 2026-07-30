package com.enterpriserag.infrastructure.adapter.rest.dto;

import java.time.Instant;
import java.util.UUID;

public record IngestResponse(
        UUID documentId,
        String status,
        String message,
        Instant timestamp
) {
    public static IngestResponse success(UUID documentId) {
        return new IngestResponse(documentId, "SUCCESS",
                "Document ingested and indexed successfully", Instant.now());
    }

    public static IngestResponse error(String message) {
        return new IngestResponse(null, "ERROR", message, Instant.now());
    }
}
