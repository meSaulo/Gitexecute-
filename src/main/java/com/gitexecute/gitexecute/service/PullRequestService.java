package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.dto.response.PullRequestDetailResponse;
import com.gitexecute.gitexecute.dto.response.PullRequestSummaryResponse;
import com.gitexecute.gitexecute.entity.PullRequestEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.exception.BadRequestException;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.PullRequestRepository;
import com.gitexecute.gitexecute.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Pull Requests dos repositórios conectados do usuário (cada PR pertence a uma tarefa). */
@Service
public class PullRequestService {

    private static final Set<String> STATES = Set.of("OPEN", "DRAFT", "MERGED", "CLOSED");

    private final TaskRepository tasks;
    private final PullRequestRepository pullRequests;
    private final TimelineService timeline;

    public PullRequestService(TaskRepository tasks, PullRequestRepository pullRequests, TimelineService timeline) {
        this.tasks = tasks;
        this.pullRequests = pullRequests;
        this.timeline = timeline;
    }

    // state (opcional): OPEN, DRAFT, MERGED ou CLOSED. Mais recentemente atualizados primeiro.
    @Transactional(readOnly = true)
    public List<PullRequestSummaryResponse> list(String email, UUID repositoryId, String state) {

        String wanted = state == null || state.isBlank() ? null : state.trim().toUpperCase(Locale.ROOT);
        if (wanted != null && !STATES.contains(wanted)) {
            throw new BadRequestException("Estado inválido: use OPEN, DRAFT, MERGED ou CLOSED");
        }

        List<TaskEntity> scope = tasks.findActiveByOwnerEmail(email).stream()
                .filter(t -> repositoryId == null || t.getBranch().getRepository().getId().equals(repositoryId))
                .toList();

        if (scope.isEmpty()) {
            return List.of();
        }

        return pullRequests.findByTaskIn(scope).stream()
                .filter(pr -> wanted == null || stateOf(pr).equals(wanted))
                .sorted(Comparator.comparing(PullRequestEntity::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(PullRequestService::toSummary)
                .toList();
    }

    // Um PR com a linha do tempo completa da branch (criação, commits, revisões, merge...)
    @Transactional(readOnly = true)
    public PullRequestDetailResponse detail(UUID pullRequestId) {

        PullRequestEntity pr = pullRequests.findById(pullRequestId).orElseThrow(ResourceNotFoundException::new);
        TaskEntity task = pr.getTask();

        return new PullRequestDetailResponse(
                toSummary(pr),
                timeline.forBranch(task.getBranch().getRepository(), task.getBranch()).events()
        );
    }

    static String stateOf(PullRequestEntity pr) {
        if (pr.isMerged()) return "MERGED";
        if ("closed".equalsIgnoreCase(pr.getStatus())) return "CLOSED";
        if (pr.isDraft()) return "DRAFT";
        return "OPEN";
    }

    static PullRequestSummaryResponse toSummary(PullRequestEntity pr) {
        TaskEntity task = pr.getTask();
        return new PullRequestSummaryResponse(
                pr.getId(),
                pr.getNumber() == null ? 0 : pr.getNumber(),
                pr.getTitle(),
                pr.getUrl(),
                stateOf(pr),
                pr.getReviewState().name(),
                task.getId(),
                task.getTitle(),
                task.getBranch().getRepository().getName(),
                task.getBranch().getRepository().getId(),
                task.getBranch().getName(),
                pr.getCreatedAt(),
                pr.getUpdatedAt()
        );
    }
}
