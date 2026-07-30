package com.enterpriserag.application.port.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DocumentEvent(
        UUID eventId,
        DocumentEventType type,
        UUID documentId,
        String documentContent,
        Map<String, String> metadata,
        Instant timestamp
) {
    public enum DocumentEventType {
        DOCUMENT_INGESTED,
        DOCUMENT_PROCESSED,
        DOCUMENT_FAILED
    }

    public static DocumentEvent ingested(UUID documentId, String content, Map<String, String> metadata) {
        return new DocumentEvent(
                UUID.randomUUID(),
                DocumentEventType.DOCUMENT_INGESTED,
                documentId,
                content,
                metadata,
                Instant.now()
        );
    }
}
