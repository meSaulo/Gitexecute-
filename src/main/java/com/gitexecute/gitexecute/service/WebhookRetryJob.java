package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.entity.WebhookEventEntity;
import com.gitexecute.gitexecute.repository.WebhookEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

// A cada minuto, tenta de novo os eventos que falharam (no máximo 3 tentativas).
@Component
public class WebhookRetryJob {

    private static final Logger log = LoggerFactory.getLogger(WebhookRetryJob.class);
    static final int MAX_ATTEMPTS = 3;

    private final WebhookEventRepository events;
    private final WebhookWorker worker;

    public WebhookRetryJob(WebhookEventRepository events, WebhookWorker worker) {
        this.events = events;
        this.worker = worker;
    }

    @Scheduled(fixedDelay = 60_000)
    public void run() {
        retryPending(Duration.ofMinutes(1));
    }

    // devolve quantos eventos foram reenviados ao processamento
    public int retryPending(Duration minAge) {

        List<WebhookEventEntity> pending = events
                .findByProcessedFalseAndAttemptsLessThanAndCreatedAtBeforeOrderByCreatedAtAsc(
                        MAX_ATTEMPTS, LocalDateTime.now().minus(minAge));

        pending.forEach(event -> worker.process(event.getId()));

        if (!pending.isEmpty()) {
            log.info("Reprocessando {} evento(s) pendente(s)", pending.size());
        }

        return pending.size();
    }
}
