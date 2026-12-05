package com.gitexecute.gitexecute.domain.rules;

import com.gitexecute.gitexecute.domain.enums.ReviewState;
import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.domain.rules.TaskStatusCalculator.PullRequestInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskStatusCalculatorTest {

    private static PullRequestInfo openPr(ReviewState review) {
        return new PullRequestInfo(true, false, false, review);
    }

    @Test
    void semPrEBranchExisteEmAndamento() {
        assertEquals(TaskStatus.IN_PROGRESS, TaskStatusCalculator.calculate(false, null));
    }

    @Test
    void prAbertoVaiParaReview() {
        assertEquals(TaskStatus.IN_REVIEW,
                TaskStatusCalculator.calculate(false, openPr(ReviewState.NONE)));
    }

    @Test
    void prDraftContinuaEmAndamento() {
        assertEquals(TaskStatus.IN_PROGRESS,
                TaskStatusCalculator.calculate(false,
                        new PullRequestInfo(true, false, true, ReviewState.NONE)));
    }

    @Test
    void reviewPedeMudancasEAprova() {
        assertEquals(TaskStatus.CHANGES_REQUESTED,
                TaskStatusCalculator.calculate(false, openPr(ReviewState.CHANGES_REQUESTED)));
        assertEquals(TaskStatus.APPROVED,
                TaskStatusCalculator.calculate(false, openPr(ReviewState.APPROVED)));
    }

    @Test
    void mergeSempreVenceMesmoComBranchApagada() {
        assertEquals(TaskStatus.DONE,
                TaskStatusCalculator.calculate(true,
                        new PullRequestInfo(false, true, false, ReviewState.APPROVED)));
    }

    @Test
    void prFechadoSemMergeCancela() {
        assertEquals(TaskStatus.CANCELLED,
                TaskStatusCalculator.calculate(false,
                        new PullRequestInfo(false, false, false, ReviewState.NONE)));
    }

    @Test
    void branchApagadaSemMergeCancela() {
        assertEquals(TaskStatus.CANCELLED, TaskStatusCalculator.calculate(true, null));
    }
}
