package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.domain.enums.SubtaskStatus;
import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.domain.enums.TaskType;
import com.gitexecute.gitexecute.dto.response.DashboardResponse;
import com.gitexecute.gitexecute.dto.response.DashboardResponse.*;
import com.gitexecute.gitexecute.entity.*;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Números do dashboard, só dos repositórios conectados do usuário.
 * Por padrão ignora main/develop (veja ProtectedBranches). Agrega em memória:
 * para equipes pequenas é simples e fácil de testar.
 */
@Service
public class DashboardService {

    private static final List<TaskStatus> STATUSES = List.of(
            TaskStatus.IN_PROGRESS, TaskStatus.IN_REVIEW, TaskStatus.CHANGES_REQUESTED,
            TaskStatus.APPROVED, TaskStatus.DONE, TaskStatus.CANCELLED);

    private final UserRepository users;
    private final RepositoryRepository repositories;
    private final BranchRepository branches;
    private final TaskRepository tasks;
    private final SubtaskRepository subtasks;
    private final PullRequestRepository pullRequests;
    private final WebhookEventRepository events;
    private final ProtectedBranches protectedBranches;

    public DashboardService(
            UserRepository users,
            RepositoryRepository repositories,
            BranchRepository branches,
            TaskRepository tasks,
            SubtaskRepository subtasks,
            PullRequestRepository pullRequests,
            WebhookEventRepository events,
            ProtectedBranches protectedBranches
    ) {
        this.users = users;
        this.repositories = repositories;
        this.branches = branches;
        this.tasks = tasks;
        this.subtasks = subtasks;
        this.pullRequests = pullRequests;
        this.events = events;
        this.protectedBranches = protectedBranches;
    }

    @Transactional(readOnly = true)
    public DashboardResponse build(String email, UUID repositoryId, TaskType type, boolean includeProtected) {

        UserEntity user = users.findByEmail(email).orElseThrow(ResourceNotFoundException::new);

        List<RepositoryEntity> repos = repositories.findByUserIdAndDisconnectedAtIsNull(user.getId()).stream()
                .filter(r -> repositoryId == null || r.getId().equals(repositoryId))
                .toList();

        List<TaskEntity> allTasks = tasks.findActiveByOwnerEmail(email);

        List<RepositoryStats> perRepository = new ArrayList<>();
        List<TaskEntity> totalTasks = new ArrayList<>();
        int totalBranches = 0;
        long totalCommits = 0;

        for (RepositoryEntity repo : repos) {

            List<TaskEntity> repoTasks = allTasks.stream()
                    .filter(t -> t.getBranch().getRepository().getId().equals(repo.getId()))
                    .filter(t -> includeProtected || !protectedBranches.isProtected(t.getBranch().getName()))
                    .filter(t -> type == null || t.getType() == type)
                    .toList();

            // branches no escopo: todas (sem as protegidas) ou, com filtro de tipo, as das tarefas filtradas
            List<BranchEntity> scope = type == null
                    ? branches.findByRepositoryId(repo.getId()).stream()
                            .filter(b -> includeProtected || !protectedBranches.isProtected(b.getName()))
                            .toList()
                    : repoTasks.stream().map(TaskEntity::getBranch).distinct().toList();

            int branchCount = (int) scope.stream().filter(b -> !b.isDeleted()).count();

            Set<String> names = new HashSet<>();
            scope.forEach(b -> names.add(b.getName()));
            long commits = names.isEmpty() ? 0 : Optional.ofNullable(events.sumCommits(repo.getId(), names)).orElse(0L);

            perRepository.add(new RepositoryStats(repo.getId(), repo.getName(), repo.getUrl(),
                    stats(repoTasks, branchCount, commits)));

            totalTasks.addAll(repoTasks);
            totalBranches += branchCount;
            totalCommits += commits;
        }

        return new DashboardResponse(
                new Filters(repositoryId, type, includeProtected, protectedBranches.names()),
                stats(totalTasks, totalBranches, totalCommits),
                perRepository
        );
    }

    private Stats stats(List<TaskEntity> scope, int branchCount, long commits) {

        Map<TaskStatus, Integer> byStatus = new LinkedHashMap<>();
        STATUSES.forEach(s -> byStatus.put(s, 0));
        Map<TaskType, Integer> byType = new LinkedHashMap<>();
        for (TaskType t : TaskType.values()) byType.put(t, 0);

        for (TaskEntity task : scope) {
            byStatus.merge(task.getStatus(), 1, Integer::sum);
            byType.merge(task.getType(), 1, Integer::sum);
        }

        int done = 0, inProgress = 0, pending = 0;
        int open = 0, draft = 0, merged = 0, closed = 0;

        if (!scope.isEmpty()) {

            for (SubtaskEntity sub : subtasks.findByTaskIn(scope)) {
                if (sub.getStatus() == SubtaskStatus.DONE) done++;
                else if (sub.getStatus() == SubtaskStatus.IN_PROGRESS) inProgress++;
                else pending++;
            }

            for (PullRequestEntity pr : pullRequests.findByTaskIn(scope)) {
                if (pr.isMerged()) merged++;
                else if ("closed".equalsIgnoreCase(pr.getStatus())) closed++;
                else if (pr.isDraft()) draft++;
                else open++;
            }
        }

        int total = done + inProgress + pending;

        return new Stats(
                branchCount,
                scope.size(),
                byStatus,
                byType,
                new SubtaskStats(total, done, inProgress, pending, total == 0 ? 0 : Math.round(done * 100f / total)),
                new PullRequestStats(open, draft, merged, closed),
                commits
        );
    }
}
