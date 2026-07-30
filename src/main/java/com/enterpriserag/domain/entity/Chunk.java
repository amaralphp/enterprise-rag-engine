package com.enterpriserag.domain.entity;

import java.util.UUID;

public record Chunk(UUID id, UUID documentId, String content, double[] embedding, int index) {

    public Chunk withEmbedding(double[] newEmbedding) {
        return new Chunk(id, documentId, content, newEmbedding, index);
    }
}
