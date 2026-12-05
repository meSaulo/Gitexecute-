package com.gitexecute.gitexecute.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gitexecute.gitexecute.entity.WebhookEventEntity;
import com.gitexecute.gitexecute.repository.WebhookEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Aplica um evento já gravado às tarefas, em segundo plano (uma thread só, para manter a ordem).
 * Precisa ser um componente separado: chamar um método @Async da própria classe não roda em segundo plano.
 * Só marca "processado" depois de dar certo; se falhar, conta a tentativa e o agendador tenta de novo.
 */
@Component
public class WebhookWorker {

    private static final Logger log = LoggerFactory.getLogger(WebhookWorker.class);

    private final WebhookEventRepository events;
    private final WebhookService webhookService;
    private final ObjectMapper objectMapper;

    public WebhookWorker(
            WebhookEventRepository events,
            WebhookService webhookService,
            ObjectMapper objectMapper
    ) {
        this.events = events;
        this.webhookService = webhookService;
        this.objectMapper = objectMapper;
    }

    @Async("webhookExecutor")
    public void process(UUID eventId) {

        WebhookEventEntity event = events.findById(eventId).orElse(null);

        if (event == null || event.isProcessed()) {
            return;
        }

        try {

            Map<String, Object> payload = objectMapper.readValue(
                    event.getPayload(),
                    new TypeReference<Map<String, Object>>() {}
            );

            webhookService.dispatch(event.getEventType(), payload);

            event.setProcessed(true);

        } catch (Exception e) {

            event.setAttempts(event.getAttempts() + 1);
            log.error("Falha ao processar o evento {} (tentativa {}): {}",
                    eventId, event.getAttempts(), e.getMessage());
        }

        events.save(event);
    }
}
