package com.gitexecute.gitexecute.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

// state: OPEN (aberto), DRAFT (rascunho), MERGED (com merge) ou CLOSED (fechado sem merge)
public record PullRequestSummaryResponse(
        UUID id,
        int number,
        String title,
        String url,
        String state,
        String review,
        UUID taskId,
        String taskTitle,
        String repository,
        UUID repositoryId,
        String branch,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
