package com.gitexecute.gitexecute.dto.response;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.domain.enums.TaskType;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskCardResponse(
        UUID id,
        String title,
        TaskType type,
        TaskStatus status,
        String branch,
        String repository,
        UUID repositoryId,
        int done,
        int total,
        int percent,
        Integer prNumber,
        String prUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
