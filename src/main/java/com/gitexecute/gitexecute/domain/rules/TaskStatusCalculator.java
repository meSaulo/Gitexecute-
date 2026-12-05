package com.gitexecute.gitexecute.domain.rules;

import com.gitexecute.gitexecute.domain.enums.ReviewState;
import com.gitexecute.gitexecute.domain.enums.TaskStatus;


public final class TaskStatusCalculator {

    public record PullRequestInfo(
            boolean open,
            boolean merged,
            boolean draft,
            ReviewState review
    ) {
        public PullRequestInfo {
            if (review == null) {
                review = ReviewState.NONE;
            }
        }
    }

    private TaskStatusCalculator() {}

    public static TaskStatus calculate(boolean branchDeleted, PullRequestInfo pr) {

        if (pr != null && pr.merged()) {
            return TaskStatus.DONE;
        }

        if (pr != null && !pr.open()) {
            return TaskStatus.CANCELLED;
        }

        if (branchDeleted) {
            return TaskStatus.CANCELLED;
        }

        if (pr != null && !pr.draft()) {
            return switch (pr.review()) {
                case CHANGES_REQUESTED -> TaskStatus.CHANGES_REQUESTED;
                case APPROVED -> TaskStatus.APPROVED;
                case NONE -> TaskStatus.IN_REVIEW;
            };
        }

        return TaskStatus.IN_PROGRESS;
    }
}
