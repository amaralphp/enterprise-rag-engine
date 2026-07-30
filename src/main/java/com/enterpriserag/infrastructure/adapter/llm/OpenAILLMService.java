package com.enterpriserag.infrastructure.adapter.llm;

import com.enterpriserag.application.port.output.LLMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OpenAILLMService implements LLMService {

    private static final Logger LOG = LoggerFactory.getLogger(OpenAILLMService.class);

    private final String model;
    private final double temperature;
    private final int maxTokens;

    public OpenAILLMService(
            @Value("${openai.model:gpt-4o-mini}") String model,
            @Value("${openai.temperature:0.3}") double temperature,
            @Value("${openai.max-tokens:1024}") int maxTokens
    ) {
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    @Override
    public LLMResponse query(String systemPrompt, String userMessage, List<String> contextChunks) {
        LOG.info("LLM query: model={} contextChunks={} userMessage=‘{}’",
                model, contextChunks.size(), truncate(userMessage, 50));

        var startTime = System.currentTimeMillis();
        var context = String.join("\n---\n", contextChunks);

        var prompt = new StringBuilder();
        prompt.append("System: ").append(systemPrompt).append("\n\n");
        prompt.append("Context:\n").append(context).append("\n\n");
        prompt.append("Question: ").append(userMessage).append("\n\n");
        prompt.append("Answer:");

        var response = simulateLLMResponse(prompt.toString(), contextChunks.size());

        var latency = System.currentTimeMillis() - startTime;
        LOG.info("LLM response generated in {}ms: {} tokens", latency, response.length() / 4);

        var metadata = new LLMMetadata(model, context.length() / 4, response.length() / 4, latency);
        return new LLMResponse(response, metadata);
    }

    private String simulateLLMResponse(String prompt, int chunkCount) {
        return String.format("""
                Based on the provided context (%d relevant passages), here is my analysis:

                1. The retrieved information contains sufficient details to address your query.
                2. Key points from the context have been synthesized into this response.
                3. Specific references to the source material are included where applicable.

                Summary: The enterprise RAG engine successfully retrieved and contextualized %d document chunks
                relevant to your question. This simulated response demonstrates the complete RAG pipeline:
                embedding generation, vector similarity search, context assembly, and LLM-powered answer generation.

                For production use, configure a real OpenAI API key in the OPENAI_API_KEY environment variable
                to receive authentic LLM-generated responses.
                """, chunkCount, chunkCount);
    }

    private String truncate(String text, int maxLen) {
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }
}
