package com.enterpriserag.application.port.input;

import java.util.Map;
import java.util.UUID;

public interface IngestDocumentUseCase {

    UUID ingestDocument(String content, Map<String, String> metadata);
}
