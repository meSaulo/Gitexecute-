package com.gitexecute.gitexecute.dto.request;

import com.gitexecute.gitexecute.domain.enums.TaskType;


public record AcceptSuggestionRequest(String title, TaskType type) {}
