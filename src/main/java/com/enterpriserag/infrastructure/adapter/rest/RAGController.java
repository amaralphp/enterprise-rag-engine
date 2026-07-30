package com.enterpriserag.infrastructure.adapter.rest;

import com.enterpriserag.application.port.input.IngestDocumentUseCase;
import com.enterpriserag.application.port.input.SearchUseCase;
import com.enterpriserag.infrastructure.adapter.rest.dto.IngestRequest;
import com.enterpriserag.infrastructure.adapter.rest.dto.IngestResponse;
import com.enterpriserag.infrastructure.adapter.rest.dto.SearchRequest;
import com.enterpriserag.infrastructure.adapter.rest.dto.SearchResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
public class RAGController {

    private static final Logger LOG = LoggerFactory.getLogger(RAGController.class);

    private final IngestDocumentUseCase ingestDocumentUseCase;
    private final SearchUseCase searchUseCase;

    public RAGController(IngestDocumentUseCase ingestDocumentUseCase, SearchUseCase searchUseCase) {
        this.ingestDocumentUseCase = ingestDocumentUseCase;
        this.searchUseCase = searchUseCase;
    }

    @PostMapping(value = "/documents/ingest", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IngestResponse> ingestDocument(@Valid @RequestBody IngestRequest request) {
        LOG.info("REST request to ingest document ({} chars)", request.content().length());

        var documentId = ingestDocumentUseCase.ingestDocument(request.content(), request.metadata());

        LOG.info("Document ingested successfully: {}", documentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(IngestResponse.success(documentId));
    }

    @PostMapping(value = "/search", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SearchResponse> search(@Valid @RequestBody SearchRequest request) {
        LOG.info("REST search request: '{}' topK={}", request.text(), request.topK());

        var result = searchUseCase.search(request.text(), request.filters(), request.topK());
        var response = SearchResponse.from(result.answer(), result.results(), result.metadata());

        LOG.info("Search completed: {} results found", result.results().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
