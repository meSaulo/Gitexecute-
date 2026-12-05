package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.exception.InvalidSignatureException;

import com.gitexecute.gitexecute.service.GithubSignatureService;
import com.gitexecute.gitexecute.service.GithubWebhookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/github")
public class GithubWebhookController {

    private final GithubWebhookService webhookService;
    private final GithubSignatureService signatureService;

    public GithubWebhookController(
            GithubWebhookService webhookService,
            GithubSignatureService signatureService
    ) {
        this.webhookService = webhookService;
        this.signatureService = signatureService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void receiveWebhook(
            @RequestBody String payload,
            @RequestHeader("X-GitHub-Event") String eventType,
            @RequestHeader("X-Hub-Signature-256") String signature,
            @RequestHeader(value = "X-GitHub-Delivery", required = false) String deliveryId
    ) {

        boolean valid = signatureService.isValid(payload, signature);

        if (!valid) {
            throw new InvalidSignatureException();
        }

        webhookService.handleEvent(deliveryId, eventType, payload);
    }
}