package com.enterpriserag.infrastructure.adapter.llm;

import com.enterpriserag.domain.entity.Embedding;
import com.enterpriserag.domain.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class LocalEmbeddingService implements EmbeddingService {

    private static final Logger LOG = LoggerFactory.getLogger(LocalEmbeddingService.class);

    private final int dimensions;
    private final String modelName;

    public LocalEmbeddingService(
            @Value("${rag.embedding.dimensions:384}") int dimensions,
            @Value("${rag.embedding.model:default}") String modelName
    ) {
        this.dimensions = dimensions;
        this.modelName = modelName;
    }

    @Override
    public Embedding generateEmbedding(String text) {
        var vector = computeHashEmbedding(text);
        return new Embedding(vector, modelName, dimensions);
    }

    @Override
    public List<Embedding> generateEmbeddings(List<String> texts) {
        return texts.stream()
                .map(this::generateEmbedding)
                .toList();
    }

    @Override
    public int getDimensions() {
        return dimensions;
    }

    @Override
    public String getModelName() {
        return modelName;
    }

    private double[] computeHashEmbedding(String text) {
        var bytes = text.getBytes(StandardCharsets.UTF_8);
        var vector = new double[dimensions];

        for (var i = 0; i < bytes.length; i++) {
            var idx = i % dimensions;
            vector[idx] += (bytes[i] & 0xFF) / 255.0;
        }

        var norm = 0.0;
        for (var v : vector) {
            norm += v * v;
        }
        norm = Math.sqrt(norm);

        if (norm > 0) {
            for (var i = 0; i < vector.length; i++) {
                vector[i] /= norm;
            }
        }

        LOG.trace("Generated embedding for text of length {}: dims={}", text.length(), dimensions);
        return vector;
    }
}
