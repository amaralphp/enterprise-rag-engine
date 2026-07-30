package com.enterpriserag.application.port.output;

import com.enterpriserag.domain.entity.Document;

import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository {

    void save(Document document);

    Optional<Document> findById(UUID id);

    boolean deleteById(UUID id);

    long count();
}
