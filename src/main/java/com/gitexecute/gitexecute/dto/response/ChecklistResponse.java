package com.gitexecute.gitexecute.dto.response;

import java.util.List;

public record ChecklistResponse(
        int done,
        int total,
        int percent,
        List<SubtaskResponse> items
) {}
