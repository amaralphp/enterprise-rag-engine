package com.enterpriserag.application.port.input;

import com.enterpriserag.application.port.output.LLMService;
import com.enterpriserag.domain.entity.Query;
import com.enterpriserag.domain.entity.SearchResult;

import java.util.List;
import java.util.Map;

public interface SearchUseCase {

    SearchResponse search(String text, Map<String, String> filters, int topK);

    record SearchResponse(List<SearchResult> results, String answer, LLMService.LLMMetadata metadata) {}
}
