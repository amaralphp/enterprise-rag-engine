package com.enterpriserag.application.port.output;

import java.util.List;

public interface LLMService {

    LLMResponse query(String systemPrompt, String userMessage, List<String> contextChunks);

    record LLMResponse(String content, LLMMetadata metadata) {}

    record LLMMetadata(String model, int promptTokens, int completionTokens, long latencyMs) {}
}
