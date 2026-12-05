package com.gitexecute.gitexecute.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Service
public class GithubSignatureService {

    @Value("${github.webhook.secret}")
    private String webhookSecret;

    public boolean isValid(String payload, String githubSignature) {

        try {

            String calculatedSignature = generateSignature(payload);

            return calculatedSignature.equals(githubSignature);

        } catch (Exception e) {
            return false;
        }
    }

    private String generateSignature(String payload) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec secretKeySpec = new SecretKeySpec(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        mac.init(secretKeySpec);

        byte[] hash = mac.doFinal(
                payload.getBytes(StandardCharsets.UTF_8)
        );

        return "sha256=" + bytesToHex(hash);
    }

    private String bytesToHex(byte[] bytes) {

        StringBuilder builder = new StringBuilder();

        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }

        return builder.toString();
    }
}