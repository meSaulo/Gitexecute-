package com.gitexecute.gitexecute.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.WebhookEventEntity;
import com.gitexecute.gitexecute.repository.WebhookEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Porta de entrada do webhook: rápida, só grava o evento e entrega ao WebhookWorker.
 * O GitHub espera resposta em poucos segundos, por isso o trabalho pesado fica em segundo plano.
 */
@Service
public class WebhookReceiver {

    private static final Logger log = LoggerFactory.getLogger(WebhookReceiver.class);

    private final WebhookEventRepository events;
    private final ObjectMapper objectMapper;
    private final GitEventProcessor processor;
    private final WebhookWorker worker;

    public WebhookReceiver(
            WebhookEventRepository events,
            ObjectMapper objectMapper,
            GitEventProcessor processor,
            WebhookWorker worker
    ) {
        this.events = events;
        this.objectMapper = objectMapper;
        this.processor = processor;
        this.worker = worker;
    }

    public void receive(String deliveryId, String eventType, Map<String, Object> payload) {

        String delivery = (deliveryId == null || deliveryId.isBlank()) ? null : deliveryId;

        WebhookEventEntity event = delivery == null
                ? null
                : events.findByDeliveryId(delivery).orElse(null);

        // o GitHub reenvia entregas: se já foi tratada, não faz nada
        if (event != null && event.isProcessed()) {
            log.info("Entrega {} repetida; ignorada", delivery);
            return;
        }

        if (event == null) {

            RepositoryEntity repository = processor.lookupRepository(payload);

            // repositório desconhecido ou desconectado: não guarda nada
            if (repository == null) {
                log.debug("Evento {} de repositório desconhecido ou desconectado; ignorado", eventType);
                return;
            }

            try {

                WebhookEventEntity created = new WebhookEventEntity();
                created.setDeliveryId(delivery);
                created.setEventType(eventType);
                created.setPayload(objectMapper.writeValueAsString(payload));
                created.setCreatedAt(LocalDateTime.now());
                created.setRepository(repository);
                created.setBranchName(GitEventProcessor.branchNameOf(eventType, payload));
                created.setProcessed(false);
                created.setAttempts(0);
                created.setCommitCount(GitEventProcessor.commitCountOf(eventType, payload));

                event = events.save(created);

            } catch (DataIntegrityViolationException e) {
                log.info("Entrega {} já foi recebida em paralelo", delivery);
                return;

            } catch (Exception e) {
                throw new IllegalStateException("Não foi possível guardar o evento", e);
            }
        }

        // segue em segundo plano; se a fila estiver cheia, o agendador pega depois
        try {
            worker.process(event.getId());
        } catch (RuntimeException e) {
            log.warn("Não foi possível enfileirar o evento {}: {}", event.getId(), e.getMessage());
        }
    }
}
