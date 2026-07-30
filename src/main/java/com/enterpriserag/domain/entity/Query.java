package com.enterpriserag.domain.entity;

import java.util.Map;

public record Query(String text, Map<String, String> filters, int topK) {

    public Query {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Query text must not be blank");
        }
        if (topK <= 0) {
            topK = 5;
        }
        if (filters == null) {
            filters = Map.of();
        }
    }
}
