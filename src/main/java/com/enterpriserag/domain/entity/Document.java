package com.enterpriserag.domain.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record Document(UUID id, String content, Map<String, String> metadata) {

    public Document {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Document content must not be blank");
        }
        if (metadata == null) {
            metadata = Map.of();
        }
    }

    public List<Chunk> chunk(int maxChunkSize, int overlap) {
        var chunks = new ArrayList<Chunk>();
        var words = content.split("\\s+");
        var start = 0;

        for (int i = 0; start < words.length; i++) {
            var end = Math.min(start + maxChunkSize, words.length);
            var chunkContent = String.join(" ", java.util.Arrays.copyOfRange(words, start, end));
            chunks.add(new Chunk(UUID.randomUUID(), id, chunkContent, new double[0], i));
            start = end - overlap;
            if (start >= words.length || start >= end) {
                break;
            }
        }

        return List.copyOf(chunks);
    }
}
