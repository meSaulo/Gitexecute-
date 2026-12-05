package com.gitexecute.gitexecute.dto.request;

import com.gitexecute.gitexecute.domain.enums.SubtaskStatus;

public record UpdateSubtaskStatusRequest(SubtaskStatus status) {}
