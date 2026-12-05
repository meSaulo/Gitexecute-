package com.gitexecute.gitexecute.dto.response;

import com.gitexecute.gitexecute.domain.enums.ReviewState;

public record PullRequestResponse(
        Integer number,
        String url,
        String state,
        boolean merged,
        boolean draft,
        ReviewState review
) {}
