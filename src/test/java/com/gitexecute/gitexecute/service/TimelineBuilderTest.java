package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.dto.response.CommitResponse;
import com.gitexecute.gitexecute.dto.response.TimelineEventResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineBuilderTest {

    private static final LocalDateTime AT = LocalDateTime.of(2026, 10, 29, 10, 0);

    private Optional<TimelineEventResponse> event(String type, Map<String, Object> payload) {
        return TimelineBuilder.toEvent(type, payload, AT, "app", "feature/x");
    }

    private Map<String, Object> pr(String action, boolean merged, boolean draft) {
        return Map.of("action", action, "sender", Map.of("login", "ana"),
                "pull_request", Map.of("number", 7, "title", "Login", "merged", merged, "draft", draft));
    }

    @Test
    void branchCriadaEApagada() {
        assertEquals("BRANCH_CREATED", event("create", Map.of("ref_type", "branch", "ref", "feature/x")).get().type());
        assertEquals("BRANCH_DELETED", event("delete", Map.of("ref_type", "branch", "ref", "feature/x")).get().type());
        assertFalse(event("create", Map.of("ref_type", "tag", "ref", "v1")).isPresent());
    }

    @Test
    void pullRequestEmCadaEstado() {
        assertEquals("Pull Request #7 aberto", event("pull_request", pr("opened", false, false)).get().title());
        assertEquals("Pull Request #7 aberto (rascunho)", event("pull_request", pr("opened", false, true)).get().title());
        assertEquals("Merge realizado", event("pull_request", pr("closed", true, false)).get().title());
        assertEquals("Pull Request #7 fechado sem merge", event("pull_request", pr("closed", false, false)).get().title());
        assertEquals("PULL_REQUEST_REOPENED", event("pull_request", pr("reopened", false, false)).get().type());
        assertEquals("PULL_REQUEST_READY", event("pull_request", pr("ready_for_review", false, false)).get().type());
    }

    @Test
    void ruidoViraVazio() {
        assertFalse(event("pull_request", pr("labeled", false, false)).isPresent());
        assertFalse(event("pull_request", pr("synchronize", false, false)).isPresent());
        assertFalse(event("ping", Map.of("zen", "x")).isPresent());
        assertFalse(event("push", Map.of("commits", List.of())).isPresent());
        assertFalse(TimelineBuilder.toEvent(null, null, AT, "app", "b").isPresent());
    }

    @Test
    void revisoes() {
        Map<String, Object> approved = Map.of("action", "submitted", "pull_request", Map.of("number", 7),
                "review", Map.of("state", "APPROVED", "user", Map.of("login", "bia")));
        assertEquals("Aprovado por bia", event("pull_request_review", approved).get().title());
        Map<String, Object> changes = Map.of("action", "submitted", "pull_request", Map.of("number", 7),
                "review", Map.of("state", "changes_requested", "user", Map.of("login", "bia")));
        assertEquals("REVIEW_CHANGES_REQUESTED", event("pull_request_review", changes).get().type());
        assertEquals("REVIEW_DISMISSED", event("pull_request_review", Map.of("action", "dismissed", "pull_request", Map.of("number", 7), "review", Map.of())).get().type());
    }

    @Test
    void commitsDoPush() {
        Map<String, Object> payload = Map.of("commits", List.of(
                Map.of("id", "abc1234", "message", "feat: x\n\ncorpo", "url", "u", "timestamp", "2026-10-29T10:00:00-03:00", "author", Map.of("name", "Ana")),
                Map.of("message", "sem id")));
        List<CommitResponse> commits = TimelineBuilder.commitsOf(payload);
        assertEquals(1, commits.size());
        assertEquals("feat: x", commits.get(0).message());
        assertEquals("Ana", commits.get(0).author());
        assertTrue(commits.get(0).committedAt() != null);
        assertEquals("1 commit enviado", event("push", payload).get().title());
    }

    @Test
    void dataInvalidaNaoQuebra() {
        Map<String, Object> payload = Map.of("commits", List.of(Map.of("id", "a1", "message", "m", "timestamp", "ontem")));
        assertTrue(TimelineBuilder.commitsOf(payload).get(0).committedAt() == null);
    }
}
