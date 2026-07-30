package com.enterpriserag.domain.service;

import org.springframework.stereotype.Service;

@Service
public class SimilarityService {

    public double cosineSimilarity(double[] vectorA, double[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Vectors must have same dimensions");
        }

        var dotProduct = 0.0;
        var normA = 0.0;
        var normB = 0.0;

        for (var i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }

        var magnitude = Math.sqrt(normA) * Math.sqrt(normB);
        if (magnitude == 0.0) {
            return 0.0;
        }

        return dotProduct / magnitude;
    }

    public double euclideanDistance(double[] vectorA, double[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Vectors must have same dimensions");
        }

        var sum = 0.0;
        for (var i = 0; i < vectorA.length; i++) {
            var diff = vectorA[i] - vectorB[i];
            sum += diff * diff;
        }

        return Math.sqrt(sum);
    }
}
