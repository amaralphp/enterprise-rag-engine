package com.enterpriserag.application.usecase;

import com.enterpriserag.application.port.event.DocumentEvent;
import com.enterpriserag.application.port.input.IngestDocumentUseCase;
import com.enterpriserag.application.port.output.ChunkRepository;
import com.enterpriserag.application.port.output.DocumentRepository;
import com.enterpriserag.application.port.output.EmbeddingRepository;
import com.enterpriserag.domain.entity.Document;
import com.enterpriserag.domain.service.ChunkingService;
import com.enterpriserag.domain.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class IngestDocumentService implements IngestDocumentUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(IngestDocumentService.class);

    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;
    private final EmbeddingRepository embeddingRepository;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final ApplicationEventPublisher eventPublisher;

    public IngestDocumentService(
            DocumentRepository documentRepository,
            ChunkRepository chunkRepository,
            EmbeddingRepository embeddingRepository,
            ChunkingService chunkingService,
            EmbeddingService embeddingService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.embeddingRepository = embeddingRepository;
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public UUID ingestDocument(String content, Map<String, String> metadata) {
        var documentId = UUID.randomUUID();
        LOG.info("Ingesting document: {}", documentId);

        try {
            var document = new Document(documentId, content, metadata);
            documentRepository.save(document);

            var chunks = chunkingService.chunkDocument(document);
            LOG.debug("Document {} split into {} chunks", documentId, chunks.size());

            var texts = chunks.stream().map(Chunk -> Chunk.content()).toList();
            var embeddings = embeddingService.generateEmbeddings(texts);

            for (var i = 0; i < chunks.size(); i++) {
                var chunk = chunks.get(i);
                var embedding = embeddings.get(i);
                var chunkWithEmbedding = chunk.withEmbedding(embedding.vector());
                chunkRepository.save(chunkWithEmbedding);
                embeddingRepository.store(chunk.id(), embedding);
            }

            eventPublisher.publishEvent(DocumentEvent.ingested(documentId, content, metadata));
            LOG.info("Document {} ingested successfully with {} chunks", documentId, chunks.size());

            return documentId;
        } catch (Exception e) {
            LOG.error("Failed to ingest document {}: {}", documentId, e.getMessage(), e);
            eventPublisher.publishEvent(
                    new DocumentEvent(
                            UUID.randomUUID(),
                            DocumentEvent.DocumentEventType.DOCUMENT_FAILED,
                            documentId,
                            content,
                            metadata,
                            java.time.Instant.now()
                    )
            );
            throw new RuntimeException("Failed to ingest document: " + e.getMessage(), e);
        }
    }
}
