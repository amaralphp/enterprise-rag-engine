package com.enterpriserag.infrastructure.adapter.persistence;

import com.enterpriserag.application.port.output.ChunkRepository;
import com.enterpriserag.domain.entity.Chunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class RedisChunkRepository implements ChunkRepository {

    private static final Logger LOG = LoggerFactory.getLogger(RedisChunkRepository.class);
    private static final String KEY_PREFIX = "rag:chunk:";
    private static final String DOC_INDEX_KEY = "rag:chunk:by-document:";

    private final HashOperations<String, String, String> hashOps;
    private final StringRedisTemplate redisTemplate;

    public RedisChunkRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.hashOps = redisTemplate.opsForHash();
    }

    @Override
    public void save(Chunk chunk) {
        var key = KEY_PREFIX + chunk.id();
        hashOps.put(key, "id", chunk.id().toString());
        hashOps.put(key, "documentId", chunk.documentId().toString());
        hashOps.put(key, "content", chunk.content());
        hashOps.put(key, "index", String.valueOf(chunk.index()));

        redisTemplate.opsForSet().add(DOC_INDEX_KEY + chunk.documentId(), chunk.id().toString());

        LOG.trace("Chunk saved: {}", chunk.id());
    }

    @Override
    public void saveAll(List<Chunk> chunks) {
        chunks.forEach(this::save);
        LOG.debug("Saved {} chunks", chunks.size());
    }

    @Override
    public Optional<Chunk> findById(UUID id) {
        var key = KEY_PREFIX + id;
        var entries = hashOps.entries(key);
        if (entries.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToChunk(id, entries));
    }

    @Override
    public List<Chunk> findByDocumentId(UUID documentId) {
        var memberIds = redisTemplate.opsForSet().members(DOC_INDEX_KEY + documentId);
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        return memberIds.stream()
                .map(id -> findById(UUID.fromString(id)))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .sorted(Comparator.comparingInt(Chunk::index))
                .toList();
    }

    @Override
    public List<Chunk> findAll() {
        var keys = redisTemplate.keys(KEY_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        return keys.stream()
                .filter(k -> !k.contains(":by-document:"))
                .map(key -> {
                    var id = UUID.fromString(key.substring(KEY_PREFIX.length()));
                    return findById(id);
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    public boolean deleteById(UUID id) {
        var key = KEY_PREFIX + id;
        var deleted = redisTemplate.delete(key);
        LOG.debug("Chunk deleted: {} success={}", id, deleted);
        return deleted;
    }

    @Override
    public long count() {
        var keys = redisTemplate.keys(KEY_PREFIX + "*");
        return keys != null ? keys.size() : 0L;
    }

    private Chunk mapToChunk(UUID id, Map<String, String> entries) {
        return new Chunk(
                id,
                UUID.fromString(entries.get("documentId")),
                entries.get("content"),
                new double[0],
                Integer.parseInt(entries.getOrDefault("index", "0"))
        );
    }
}
