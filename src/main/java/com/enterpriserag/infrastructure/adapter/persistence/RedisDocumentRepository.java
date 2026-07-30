package com.enterpriserag.infrastructure.adapter.persistence;

import com.enterpriserag.application.port.output.DocumentRepository;
import com.enterpriserag.domain.entity.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RedisDocumentRepository implements DocumentRepository {

    private static final Logger LOG = LoggerFactory.getLogger(RedisDocumentRepository.class);
    private static final String KEY_PREFIX = "rag:document:";

    private final HashOperations<String, String, String> hashOps;
    private final StringRedisTemplate redisTemplate;

    public RedisDocumentRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.hashOps = redisTemplate.opsForHash();
    }

    @Override
    public void save(Document document) {
        var key = KEY_PREFIX + document.id();
        hashOps.put(key, "id", document.id().toString());
        hashOps.put(key, "content", document.content());
        document.metadata().forEach((k, v) ->
                hashOps.put(key, "meta:" + k, v)
        );
        LOG.debug("Document saved to Redis: {}", document.id());
    }

    @Override
    public Optional<Document> findById(UUID id) {
        var key = KEY_PREFIX + id;
        var entries = hashOps.entries(key);
        if (entries.isEmpty()) {
            return Optional.empty();
        }

        var content = entries.get("content");
        if (content == null) {
            return Optional.empty();
        }

        var metadata = new java.util.HashMap<String, String>();
        entries.forEach((k, v) -> {
            if (k.startsWith("meta:")) {
                metadata.put(k.substring(5), v);
            }
        });

        return Optional.of(new Document(id, content, Map.copyOf(metadata)));
    }

    @Override
    public boolean deleteById(UUID id) {
        var key = KEY_PREFIX + id;
        var deleted = redisTemplate.delete(key);
        LOG.debug("Document deleted from Redis: {} success={}", id, deleted);
        return deleted;
    }

    @Override
    public long count() {
        var keys = redisTemplate.keys(KEY_PREFIX + "*");
        return keys != null ? keys.size() : 0L;
    }
}
