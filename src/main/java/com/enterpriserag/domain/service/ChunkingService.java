package com.enterpriserag.domain.service;

import com.enterpriserag.domain.entity.Chunk;
import com.enterpriserag.domain.entity.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChunkingService {

    private final int maxChunkSize;
    private final int overlap;

    public ChunkingService(int maxChunkSize, int overlap) {
        this.maxChunkSize = maxChunkSize;
        this.overlap = overlap;
    }

    public List<Chunk> chunkDocument(Document document) {
        return document.chunk(maxChunkSize, overlap);
    }
}
