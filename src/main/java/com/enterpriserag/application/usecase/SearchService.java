package com.enterpriserag.application.usecase;

import com.enterpriserag.application.port.input.SearchUseCase;
import com.enterpriserag.application.port.output.EmbeddingRepository;
import com.enterpriserag.application.port.output.LLMService;
import com.enterpriserag.domain.entity.Query;
import com.enterpriserag.domain.entity.SearchResult;
import com.enterpriserag.domain.service.EmbeddingService;
import com.enterpriserag.domain.service.SimilarityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SearchService implements SearchUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(SearchService.class);

    private final EmbeddingService embeddingService;
    private final EmbeddingRepository embeddingRepository;
    private final SimilarityService similarityService;
    private final LLMService llmService;

    private static final String SYSTEM_PROMPT = """
            You are an enterprise RAG assistant. Answer the user's question based strictly on the provided context.
            If the context does not contain enough information to answer, say so clearly.
            Cite specific parts of the context where possible.
            """;

    public SearchService(
            EmbeddingService embeddingService,
            EmbeddingRepository embeddingRepository,
            SimilarityService similarityService,
            LLMService llmService
    ) {
        this.embeddingService = embeddingService;
        this.embeddingRepository = embeddingRepository;
        this.similarityService = similarityService;
        this.llmService = llmService;
    }

    @Override
    public SearchResponse search(String text, Map<String, String> filters, int topK) {
        var query = new Query(text, filters, topK);
        LOG.info("Processing search query: '{}' topK={}", query.text(), query.topK());

        var queryEmbedding = embeddingService.generateEmbedding(query.text());
        LOG.debug("Query embedding generated with {} dimensions", queryEmbedding.vector().length);

        var results = embeddingRepository.findSimilar(
                queryEmbedding.vector(),
                query.topK(),
                0.0
        );
        LOG.info("Found {} similar chunks", results.size());

        var contextChunks = results.stream()
                .map(r -> r.chunk().content())
                .toList();

        var llmResponse = llmService.query(SYSTEM_PROMPT, query.text(), contextChunks);
        LOG.debug("LLM response generated: {} tokens", llmResponse.metadata().completionTokens());

        return new SearchResponse(results, llmResponse.content(), llmResponse.metadata());
    }
}
