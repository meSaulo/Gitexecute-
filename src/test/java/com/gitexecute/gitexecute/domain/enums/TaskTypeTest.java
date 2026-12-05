package com.gitexecute.gitexecute.domain.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskTypeTest {

    @Test
    void gitflow() {
        assertEquals(TaskType.FEATURE, TaskType.fromBranch("feature/login"));
        assertEquals(TaskType.RELEASE, TaskType.fromBranch("release/1.2.0"));
        assertEquals(TaskType.HOTFIX, TaskType.fromBranch("hotfix/pagamento"));
        assertEquals(TaskType.BUGFIX, TaskType.fromBranch("bugfix/carrinho"));
    }

    @Test
    void githubFlowEConventionalCommits() {
        assertEquals(TaskType.FEATURE, TaskType.fromBranch("feat/pix"));
        assertEquals(TaskType.BUGFIX, TaskType.fromBranch("fix/login"));
        assertEquals(TaskType.DOCS, TaskType.fromBranch("docs/readme"));
        assertEquals(TaskType.REFACTOR, TaskType.fromBranch("refactor/service"));
        assertEquals(TaskType.CHORE, TaskType.fromBranch("chore/deps"));
    }

    @Test
    void separadoresEMaiusculas() {
        assertEquals(TaskType.BUGFIX, TaskType.fromBranch("fix-login"));
        assertEquals(TaskType.CHORE, TaskType.fromBranch("chore_deps"));
        assertEquals(TaskType.FEATURE, TaskType.fromBranch("Feature/Login"));
    }

    @Test
    void semPrefixoConhecidoEhOutro() {
        assertEquals(TaskType.OTHER, TaskType.fromBranch("minha-branch"));
        assertEquals(TaskType.OTHER, TaskType.fromBranch("main"));
        assertEquals(TaskType.OTHER, TaskType.fromBranch(null));
        assertEquals(TaskType.OTHER, TaskType.fromBranch("  "));
    }
}
