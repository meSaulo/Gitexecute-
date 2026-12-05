package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.repository.PullRequestRepository;

import com.gitexecute.gitexecute.entity.PullRequestEntity;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.SubtaskEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.entity.TaskSuggestionEntity;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.BranchRepository;
import com.gitexecute.gitexecute.repository.RepositoryRepository;
import com.gitexecute.gitexecute.repository.SubtaskRepository;
import com.gitexecute.gitexecute.repository.TaskRepository;
import com.gitexecute.gitexecute.repository.TaskSuggestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Confere se o recurso pedido pertence ao usuário logado.
 * Dono = o usuário dono do repositório. Se não existir OU for de outra
 * pessoa, a resposta é a mesma: 404.
 */
@Service
public class AccessGuard {

    private final RepositoryRepository repositories;
    private final BranchRepository branches;
    private final TaskRepository tasks;
    private final SubtaskRepository subtasks;
    private final TaskSuggestionRepository suggestions;
    private final PullRequestRepository pullRequests;

    public AccessGuard(
            RepositoryRepository repositories,
            BranchRepository branches,
            TaskRepository tasks,
            SubtaskRepository subtasks,
            TaskSuggestionRepository suggestions,
            PullRequestRepository pullRequests
    ) {
        this.repositories = repositories;
        this.branches = branches;
        this.tasks = tasks;
        this.subtasks = subtasks;
        this.suggestions = suggestions;
        this.pullRequests = pullRequests;
    }

    @Transactional(readOnly = true)
    public RepositoryEntity repository(UUID id, String email) {
        RepositoryEntity repository = repositories.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        return owned(repository, email);
    }

    @Transactional(readOnly = true)
    public BranchEntity branch(UUID id, String email) {
        BranchEntity branch = branches.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        owned(branch.getRepository(), email);
        return branch;
    }

    @Transactional(readOnly = true)
    public TaskEntity task(UUID id, String email) {
        TaskEntity task = tasks.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        owned(task.getBranch().getRepository(), email);
        return task;
    }

    @Transactional(readOnly = true)
    public SubtaskEntity subtask(UUID id, String email) {
        SubtaskEntity subtask = subtasks.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        owned(subtask.getTask().getBranch().getRepository(), email);
        return subtask;
    }

    @Transactional(readOnly = true)
    public TaskSuggestionEntity suggestion(UUID id, String email) {
        TaskSuggestionEntity suggestion = suggestions.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        owned(suggestion.getRepository(), email);
        return suggestion;
    }

    private static RepositoryEntity owned(RepositoryEntity repository, String email) {

        boolean isOwner = repository != null
                && repository.getUser() != null
                && email != null
                && email.equalsIgnoreCase(repository.getUser().getEmail());

        if (!isOwner) {
            throw new ResourceNotFoundException();
        }

        return repository;
    }

    @Transactional(readOnly = true)
    public PullRequestEntity pullRequest(UUID id, String email) {
        PullRequestEntity pullRequest = pullRequests.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        owned(pullRequest.getTask().getBranch().getRepository(), email);
        return pullRequest;
    }
}
