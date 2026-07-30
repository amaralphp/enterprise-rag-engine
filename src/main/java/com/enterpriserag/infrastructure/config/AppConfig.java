package com.enterpriserag.infrastructure.config;

import com.enterpriserag.domain.service.ChunkingService;
import com.enterpriserag.domain.service.SimilarityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.embedded.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;

@Configuration
public class AppConfig {

    private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);

    @Bean
    public ChunkingService chunkingService(
            @Value("${rag.chunk.max-size:512}") int maxChunkSize,
            @Value("${rag.chunk.overlap:64}") int overlap
    ) {
        LOG.info("Configuring chunking: maxSize={} overlap={}", maxChunkSize, overlap);
        return new ChunkingService(maxChunkSize, overlap);
    }

    @Bean
    @ConditionalOnMissingBean
    public SimilarityService similarityService() {
        return new SimilarityService();
    }

    @Bean
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutor() {
        LOG.info("Enabling virtual threads for Tomcat");
        return handler -> handler.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    }
}
