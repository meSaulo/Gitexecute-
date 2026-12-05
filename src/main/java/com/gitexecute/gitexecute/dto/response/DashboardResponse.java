package com.gitexecute.gitexecute.dto.response;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.domain.enums.TaskType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record DashboardResponse(
        Filters filters,
        Stats total,
        List<RepositoryStats> repositories
) {
    public record Filters(UUID repositoryId, TaskType type, boolean includeProtected, List<String> protectedBranches) {}

    public record Stats(
            int branches,
            int tasks,
            Map<TaskStatus, Integer> tasksByStatus,
            Map<TaskType, Integer> tasksByType,
            SubtaskStats subtasks,
            PullRequestStats pullRequests,
            long commits
    ) {}

    public record SubtaskStats(int total, int done, int inProgress, int pending, int percentDone) {}


    public record PullRequestStats(int open, int draft, int merged, int closed) {}

    public record RepositoryStats(UUID id, String name, String url, Stats stats) {}
}
