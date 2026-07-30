package com.enterpriserag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class EnterpriseRagEngineApplication {

    private static final Logger LOG = LoggerFactory.getLogger(EnterpriseRagEngineApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(EnterpriseRagEngineApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        LOG.info("""

                ╔══════════════════════════════════════════════════╗
                ║     Enterprise RAG Engine is ready               ║
                ║     API: http://localhost:8080/api                ║
                ║     Health: http://localhost:8080/api/health      ║
                ╚══════════════════════════════════════════════════╝
                """);
    }
}
