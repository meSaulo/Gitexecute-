package com.gitexecute.gitexecute.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gitexecute.gitexecute.dto.response.CommitResponse;
import com.gitexecute.gitexecute.dto.response.TaskTimelineResponse;
import com.gitexecute.gitexecute.dto.response.TimelineEventResponse;
import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.WebhookEventEntity;
import com.gitexecute.gitexecute.repository.WebhookEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Monta histórico e atividade a partir dos eventos do GitHub que o sistema já guarda (webhook_events). */
@Service
public class TimelineService {

    private static final int MAX_COMMITS = 100;

    private final WebhookEventRepository events;
    private final ObjectMapper objectMapper;
    private final ProtectedBranches protectedBranches;

    public TimelineService(WebhookEventRepository events, ObjectMapper objectMapper, ProtectedBranches protectedBranches) {
        this.events = events;
        this.objectMapper = objectMapper;
        this.protectedBranches = protectedBranches;
    }

    // Linha do tempo e commits de uma branch (do mais antigo ao mais novo; commits do mais novo ao mais antigo)
    @Transactional(readOnly = true)
    public TaskTimelineResponse forBranch(RepositoryEntity repository, BranchEntity branch) {

        List<TimelineEventResponse> timeline = new ArrayList<>();
        Map<String, CommitResponse> commits = new LinkedHashMap<>();

        for (WebhookEventEntity event : events.findByRepositoryAndBranchNameOrderByCreatedAtAsc(repository, branch.getName())) {

            Optional<Map<String, Object>> payload = parse(event);
            if (payload.isEmpty()) continue;

            TimelineBuilder.toEvent(event.getEventType(), payload.get(), event.getCreatedAt(), repository.getName(), branch.getName())
                    .ifPresent(timeline::add);

            if ("push".equals(event.getEventType())) {
                for (CommitResponse c : TimelineBuilder.commitsOf(payload.get())) {
                    commits.putIfAbsent(c.sha(), c);
                }
            }
        }

        List<CommitResponse> newestFirst = new ArrayList<>(commits.values());
        java.util.Collections.reverse(newestFirst);

        return new TaskTimelineResponse(
                timeline,
                newestFirst.size() > MAX_COMMITS ? newestFirst.subList(0, MAX_COMMITS) : newestFirst
        );
    }

    // Atividade recente dos repositórios informados (mais novos primeiro), sem as branches protegidas
    @Transactional(readOnly = true)
    public List<TimelineEventResponse> activity(Collection<RepositoryEntity> repositories, int limit) {

        if (repositories.isEmpty() || limit <= 0) {
            return List.of();
        }

        // busca mais do que o limite porque parte dos eventos (rótulos, edições...) não vira atividade
        List<WebhookEventEntity> recent = events.findByRepositoryInOrderByCreatedAtDesc(
                repositories, PageRequest.of(0, Math.min(limit * 8, 400)));

        List<TimelineEventResponse> out = new ArrayList<>();

        for (WebhookEventEntity event : recent) {

            if (protectedBranches.isProtected(event.getBranchName())) continue;

            parse(event)
                    .flatMap(p -> TimelineBuilder.toEvent(event.getEventType(), p, event.getCreatedAt(),
                            event.getRepository() == null ? null : event.getRepository().getName(), event.getBranchName()))
                    .ifPresent(out::add);

            if (out.size() >= limit) break;
        }

        out.sort(Comparator.comparing(TimelineEventResponse::at, Comparator.nullsLast(Comparator.reverseOrder())));
        return out;
    }

    private Optional<Map<String, Object>> parse(WebhookEventEntity event) {
        try {
            return Optional.ofNullable(objectMapper.readValue(event.getPayload(), new TypeReference<Map<String, Object>>() {}));
        } catch (Exception e) {
            return Optional.empty(); // evento ilegível não derruba o histórico
        }
    }
}
