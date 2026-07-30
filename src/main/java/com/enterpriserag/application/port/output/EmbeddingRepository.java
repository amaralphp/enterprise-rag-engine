package com.enterpriserag.application.port.output;

import com.enterpriserag.domain.entity.Embedding;
import com.enterpriserag.domain.entity.SearchResult;

import java.util.List;
import java.util.UUID;

public interface EmbeddingRepository {

    void store(UUID chunkId, Embedding embedding);

    Embedding getEmbedding(UUID chunkId);

    List<SearchResult> findSimilar(double[] queryVector, int topK, double similarityThreshold);

    boolean delete(UUID chunkId);

    long count();
}
