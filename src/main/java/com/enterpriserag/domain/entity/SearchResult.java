package com.enterpriserag.domain.entity;

public record SearchResult(Chunk chunk, double score) implements Comparable<SearchResult> {

    @Override
    public int compareTo(SearchResult other) {
        return Double.compare(other.score, this.score);
    }
}
