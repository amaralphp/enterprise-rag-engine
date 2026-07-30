package com.enterpriserag.infrastructure.adapter.persistence;

import com.enterpriserag.application.port.output.EmbeddingRepository;
import com.enterpriserag.application.port.output.ChunkRepository;
import com.enterpriserag.domain.entity.Embedding;
import com.enterpriserag.domain.entity.SearchResult;
import com.enterpriserag.domain.service.SimilarityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class RedisEmbeddingRepository implements EmbeddingRepository {

    private static final Logger LOG = LoggerFactory.getLogger(RedisEmbeddingRepository.class);
    private static final String KEY_PREFIX = "rag:embedding:";
    private static final int DEFAULT_DIMENSIONS = 384;

    private final StringRedisTemplate redisTemplate;
    private final ChunkRepository chunkRepository;
    private final SimilarityService similarityService;

    public RedisEmbeddingRepository(
            StringRedisTemplate redisTemplate,
            ChunkRepository chunkRepository,
            SimilarityService similarityService
    ) {
        this.redisTemplate = redisTemplate;
        this.chunkRepository = chunkRepository;
        this.similarityService = similarityService;
    }

    @Override
    public void store(UUID chunkId, Embedding embedding) {
        var key = KEY_PREFIX + chunkId;
        var vectorStr = Arrays.stream(embedding.vector())
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));

        redisTemplate.opsForHash().put(key, "vector", vectorStr);
        redisTemplate.opsForHash().put(key, "model", embedding.model());
        redisTemplate.opsForHash().put(key, "dimensions", String.valueOf(embedding.dimensions()));

        LOG.trace("Embedding stored for chunk: {}", chunkId);
    }

    @Override
    public Embedding getEmbedding(UUID chunkId) {
        var key = KEY_PREFIX + chunkId;
        var vectorStr = (String) redisTemplate.opsForHash().get(key, "vector");
        if (vectorStr == null) {
            throw new NoSuchElementException("No embedding found for chunk: " + chunkId);
        }

        var vector = parseVector(vectorStr);
        var model = (String) redisTemplate.opsForHash().get(key, "model");
        var dimsStr = (String) redisTemplate.opsForHash().get(key, "dimensions");
        var dimensions = dimsStr != null ? Integer.parseInt(dimsStr) : vector.length;

        return new Embedding(vector, model != null ? model : "default", dimensions);
    }

    @Override
    public List<SearchResult> findSimilar(double[] queryVector, int topK, double similarityThreshold) {
        var allChunks = chunkRepository.findAll();
        LOG.debug("Computing similarity across {} chunks", allChunks.size());

        var results = new ArrayList<SearchResult>();

        for (var chunk : allChunks) {
            try {
                var embedding = getEmbedding(chunk.id());
                var score = similarityService.cosineSimilarity(queryVector, embedding.vector());

                if (score >= similarityThreshold) {
                    results.add(new SearchResult(chunk, score));
                }
            } catch (NoSuchElementException e) {
                LOG.trace("No embedding for chunk {}, skipping", chunk.id());
            }
        }

        results.sort(Comparator.naturalOrder());

        return results.stream()
                .limit(topK)
                .toList();
    }

    @Override
    public boolean delete(UUID chunkId) {
        var key = KEY_PREFIX + chunkId;
        var deleted = redisTemplate.delete(key);
        LOG.debug("Embedding deleted for chunk: {} success={}", chunkId, deleted);
        return deleted;
    }

    @Override
    public long count() {
        var keys = redisTemplate.keys(KEY_PREFIX + "*");
        return keys != null ? keys.size() : 0L;
    }

    private double[] parseVector(String vectorStr) {
        return Arrays.stream(vectorStr.split(","))
                .mapToDouble(Double::parseDouble)
                .toArray();
    }
}
