package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.dto.response.CommitResponse;
import com.gitexecute.gitexecute.dto.response.TimelineEventResponse;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Traduz um evento do GitHub (já guardado) em um item legível da linha do tempo.
 * Eventos sem interesse para o usuário (rótulos, edições, sincronizações...) viram vazio.
 */
public final class TimelineBuilder {

    private TimelineBuilder() {}

    public static Optional<TimelineEventResponse> toEvent(
            String eventType, Map<String, Object> payload, LocalDateTime at, String repository, String branch
    ) {
        if (eventType == null || payload == null) {
            return Optional.empty();
        }

        String actor = text(map(payload.get("sender")).get("login"));
        String type;
        String title;
        String description = null;

        switch (eventType) {
            case "create" -> {
                if (!"branch".equals(payload.get("ref_type"))) return Optional.empty();
                type = "BRANCH_CREATED"; title = "Branch criada"; description = text(payload.get("ref"));
            }
            case "delete" -> {
                if (!"branch".equals(payload.get("ref_type"))) return Optional.empty();
                type = "BRANCH_DELETED"; title = "Branch apagada"; description = text(payload.get("ref"));
            }
            case "push" -> {
                List<CommitResponse> commits = commitsOf(payload);
                if (commits.isEmpty()) return Optional.empty();
                type = "COMMITS_PUSHED";
                title = commits.size() == 1 ? "1 commit enviado" : commits.size() + " commits enviados";
                description = commits.get(0).message();
                String pusher = text(map(payload.get("pusher")).get("name"));
                if (pusher != null) actor = pusher;
            }
            case "pull_request" -> {
                Map<String, Object> pr = map(payload.get("pull_request"));
                String number = "#" + text(pr.get("number"));
                String action = text(payload.get("action"));
                description = text(pr.get("title"));
                if (action == null) return Optional.empty();
                switch (action) {
                    case "opened" -> { type = "PULL_REQUEST_OPENED"; title = "Pull Request " + number + (Boolean.TRUE.equals(pr.get("draft")) ? " aberto (rascunho)" : " aberto"); }
                    case "reopened" -> { type = "PULL_REQUEST_REOPENED"; title = "Pull Request " + number + " reaberto"; }
                    case "ready_for_review" -> { type = "PULL_REQUEST_READY"; title = "Pull Request " + number + " pronto para revisão"; }
                    case "converted_to_draft" -> { type = "PULL_REQUEST_DRAFT"; title = "Pull Request " + number + " voltou para rascunho"; }
                    case "closed" -> {
                        if (Boolean.TRUE.equals(pr.get("merged"))) { type = "MERGED"; title = "Merge realizado"; description = "Pull Request " + number; }
                        else { type = "PULL_REQUEST_CLOSED"; title = "Pull Request " + number + " fechado sem merge"; }
                    }
                    default -> { return Optional.empty(); }
                }
            }
            case "pull_request_review" -> {
                String action = text(payload.get("action"));
                Map<String, Object> review = map(payload.get("review"));
                String reviewer = text(map(review.get("user")).get("login"));
                if (reviewer != null) actor = reviewer;
                String who = reviewer == null ? "" : " " + (reviewer.isEmpty() ? "" : "por " + reviewer);
                description = "Pull Request #" + text(map(payload.get("pull_request")).get("number"));
                if ("dismissed".equals(action)) { type = "REVIEW_DISMISSED"; title = "Revisão dispensada"; }
                else if ("submitted".equals(action)) {
                    String state = text(review.get("state")) == null ? "" : text(review.get("state")).toLowerCase();
                    switch (state) {
                        case "approved" -> { type = "REVIEW_APPROVED"; title = "Aprovado" + who; }
                        case "changes_requested" -> { type = "REVIEW_CHANGES_REQUESTED"; title = "Mudanças solicitadas" + who; }
                        case "commented" -> { type = "REVIEW_COMMENTED"; title = "Comentário" + (reviewer == null ? "" : " de " + reviewer); }
                        default -> { return Optional.empty(); }
                    }
                } else return Optional.empty();
            }
            default -> { return Optional.empty(); }
        }
        return Optional.of(new TimelineEventResponse(type, title, description, actor, at, repository, branch));
    }

    // commits de um push (sha, primeira linha da mensagem, autor, link e data)
    public static List<CommitResponse> commitsOf(Map<String, Object> payload) {
        List<CommitResponse> out = new ArrayList<>();
        if (payload == null || !(payload.get("commits") instanceof List<?> list)) return out;
        for (Object item : list) {
            Map<String, Object> c = map(item);
            String sha = text(c.get("id"));
            if (sha == null) continue;
            String message = text(c.get("message"));
            Map<String, Object> author = map(c.get("author"));
            String name = text(author.get("name")) != null ? text(author.get("name")) : text(author.get("username"));
            out.add(new CommitResponse(
                    sha,
                    message == null ? "" : message.lines().findFirst().orElse(""),
                    name, text(c.get("url")), parse(text(c.get("timestamp")))));
        }
        return out;
    }

    private static LocalDateTime parse(String iso) {
        try {
            return iso == null ? null : OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : Map.of();
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
}
