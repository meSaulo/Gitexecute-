package com.gitexecute.gitexecute.dto.request;

import com.gitexecute.gitexecute.domain.enums.TaskType;


public record UpdateTaskRequest(String title, TaskType type) {}
