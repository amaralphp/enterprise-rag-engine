package com.enterpriserag.domain.service;

import com.enterpriserag.domain.entity.Embedding;

import java.util.List;

public interface EmbeddingService {

    Embedding generateEmbedding(String text);

    List<Embedding> generateEmbeddings(List<String> texts);

    int getDimensions();

    String getModelName();
}
