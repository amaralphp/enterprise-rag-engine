package com.enterpriserag.infrastructure.adapter.amqp;

import com.enterpriserag.application.port.event.DocumentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DocumentEventPublisher {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public DocumentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishDocumentIngested(DocumentEvent event) {
        LOG.info("Publishing document event: {} for document {}",
                event.type(), event.documentId());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                event
        );

        LOG.debug("Document event published successfully: {}", event.eventId());
    }
}
