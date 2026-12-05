package com.gitexecute.gitexecute.dto.request;

import com.gitexecute.gitexecute.domain.enums.TaskType;

import java.util.UUID;

public record CreateTaskRequest(
        UUID branchId,
        UUID userId,
        String title,
        String description,
        TaskType type   // opcional: sem ele, é inferido pelo nome da branch
) {}
