package com.gitexecute.gitexecute.dto.response;

import java.util.List;

public record PullRequestDetailResponse(PullRequestSummaryResponse pullRequest, List<TimelineEventResponse> events) {}
