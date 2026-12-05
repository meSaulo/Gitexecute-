package com.gitexecute.gitexecute.domain.enums;

import java.util.Locale;

/**
 * Tipo da tarefa, inferido pelo prefixo da branch e editável pelo usuário.
 *   Gitflow:      feature/, release/, hotfix/ (e bugfix/)
 *   GitHub Flow / Conventional Commits: feat/, fix/, docs/, refactor/, chore/ ...
 */
public enum TaskType {
    FEATURE, BUGFIX, HOTFIX, RELEASE, REFACTOR, DOCS, CHORE, OTHER;

    public static TaskType fromBranch(String branchName) {

        if (branchName == null || branchName.isBlank()) {
            return OTHER;
        }


        String prefix = branchName.trim().toLowerCase(Locale.ROOT).split("[/_-]", 2)[0];

        return switch (prefix) {
            case "feature", "feat" -> FEATURE;
            case "bugfix", "bug", "fix" -> BUGFIX;
            case "hotfix" -> HOTFIX;
            case "release" -> RELEASE;
            case "refactor" -> REFACTOR;
            case "docs", "doc" -> DOCS;
            case "chore", "test", "ci", "build" -> CHORE;
            default -> OTHER;
        };
    }
}
