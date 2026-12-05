package com.gitexecute.gitexecute.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GithubWebhookService {

    private final WebhookReceiver receiver;
    private final ObjectMapper objectMapper;

    public GithubWebhookService(
            WebhookReceiver receiver,
            ObjectMapper objectMapper
    ) {
        this.receiver = receiver;
        this.objectMapper = objectMapper;
    }

    public void handleEvent(String deliveryId, String eventType, String payload) {

        Map<String, Object> body;

        try {
            body = objectMapper.readValue(payload, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException("Payload inválido");
        }

        receiver.receive(deliveryId, eventType, body);
    }
}
