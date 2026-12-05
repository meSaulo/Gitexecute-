package com.gitexecute.gitexecute.dto.response;

import java.time.LocalDateTime;


public record TimelineEventResponse(
        String type,
        String title,
        String description,
        String actor,
        LocalDateTime at,
        String repository,
        String branch
) {}
