package com.gitexecute.gitexecute.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Branches de longa duração (main, develop...): não geram sugestão de tarefa e ficam fora do dashboard. */
@Component
public class ProtectedBranches {

    private final Set<String> names;

    public ProtectedBranches(@Value("${app.protected-branches:main,master,develop}") String csv) {
        this.names = Arrays.stream(csv.split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isProtected(String branchName) {
        return branchName != null && names.contains(branchName.trim().toLowerCase(Locale.ROOT));
    }

    public List<String> names() {
        return names.stream().sorted().toList();
    }
}
