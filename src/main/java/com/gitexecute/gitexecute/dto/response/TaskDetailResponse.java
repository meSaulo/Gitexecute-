package com.gitexecute.gitexecute.dto.response;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.domain.enums.TaskType;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskDetailResponse(
        UUID id,
        String title,
        String description,
        TaskType type,
        TaskStatus status,
        String branch,
        String repository,
        UUID repositoryId,
        PullRequestResponse pullRequest,
        ChecklistResponse checklist,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
