package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.domain.enums.TaskType;
import org.springframework.stereotype.Service;

@Service
public class BranchInterpreterService {

    public TaskType inferType(String branchName) {
        return TaskType.fromBranch(branchName);
    }

    // feature/login-form -> "Implementar Login form";  fix/carrinho -> "Corrigir Carrinho"
    public String generateTitle(String branchName) {

        TaskType type = TaskType.fromBranch(branchName);

        String rest = branchName == null ? "" : branchName.trim();
        int slash = rest.indexOf('/');
        if (slash > 0 && type != TaskType.OTHER) {
            rest = rest.substring(slash + 1);
        }
        rest = rest.replace('-', ' ').replace('_', ' ').trim();

        if (rest.isEmpty() || type == TaskType.OTHER) {
            return "Nova tarefa";
        }

        String text = capitalize(rest);

        return switch (type) {
            case FEATURE -> "Implementar " + text;
            case BUGFIX, HOTFIX -> "Corrigir " + text;
            case REFACTOR -> "Refatorar " + text;
            case DOCS -> "Documentar " + text;
            case RELEASE -> "Release " + text;
            case CHORE -> "Manutenção: " + text;
            default -> "Nova tarefa";
        };
    }

    private String capitalize(String text) {
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}
