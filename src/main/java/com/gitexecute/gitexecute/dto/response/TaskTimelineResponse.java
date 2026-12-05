package com.gitexecute.gitexecute.dto.response;

import java.util.List;

public record TaskTimelineResponse(List<TimelineEventResponse> events, List<CommitResponse> commits) {}
