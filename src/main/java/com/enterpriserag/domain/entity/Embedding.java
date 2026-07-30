package com.enterpriserag.domain.entity;

public record Embedding(double[] vector, String model, int dimensions) {

    public Embedding {
        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException("Vector must not be null or empty");
        }
        if (dimensions <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
    }
}
