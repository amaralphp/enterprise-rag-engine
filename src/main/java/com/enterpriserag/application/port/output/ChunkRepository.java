package com.enterpriserag.application.port.output;

import com.enterpriserag.domain.entity.Chunk;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChunkRepository {

    void save(Chunk chunk);

    void saveAll(List<Chunk> chunks);

    Optional<Chunk> findById(UUID id);

    List<Chunk> findByDocumentId(UUID documentId);

    List<Chunk> findAll();

    boolean deleteById(UUID id);

    long count();
}
