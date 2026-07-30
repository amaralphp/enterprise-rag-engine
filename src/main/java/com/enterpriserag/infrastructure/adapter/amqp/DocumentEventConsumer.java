package com.enterpriserag.infrastructure.adapter.amqp;

import com.enterpriserag.application.port.event.DocumentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RabbitListener(queues = RabbitMQConfig.QUEUE_NAME, concurrency = "3-5")
public class DocumentEventConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentEventConsumer.class);

    @RabbitHandler
    public void handleDocumentEvent(DocumentEvent event) {
        LOG.info("Received document event: type={} documentId={} eventId={}",
                event.type(), event.documentId(), event.eventId());

        try {
            switch (event.type()) {
                case DOCUMENT_INGESTED -> processIngestedDocument(event);
                case DOCUMENT_PROCESSED -> LOG.debug("Document already processed: {}", event.documentId());
                case DOCUMENT_FAILED -> handleFailedDocument(event);
            }
        } catch (Exception e) {
            LOG.error("Error processing event {}: {}", event.eventId(), e.getMessage(), e);
            throw new RuntimeException("Failed to process document event", e);
        }
    }

    private void processIngestedDocument(DocumentEvent event) {
        LOG.info("Processing ingested document: {} with {} content bytes",
                event.documentId(), event.documentContent() != null ? event.documentContent().length() : 0);

        LOG.debug("Document metadata: {}", event.metadata());
    }

    private void handleFailedDocument(DocumentEvent event) {
        LOG.warn("Handling failed document: {} at {}", event.documentId(), event.timestamp());
    }
}
