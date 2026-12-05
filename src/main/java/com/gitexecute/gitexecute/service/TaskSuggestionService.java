package com.gitexecute.gitexecute.service;

import java.util.Comparator;

import com.gitexecute.gitexecute.exception.ResourceNotFoundException;

import com.gitexecute.gitexecute.exception.BadRequestException;

import com.gitexecute.gitexecute.domain.enums.TaskType;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.dto.response.SuggestionResponse;
import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.TaskSuggestionEntity;
import com.gitexecute.gitexecute.exception.ConflictException;
import com.gitexecute.gitexecute.repository.TaskSuggestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TaskSuggestionService {

    private final TaskSuggestionRepository repository;
    private final BranchInterpreterService interpreter;
    private final TaskService taskService;
    private final EventReplayService replayService;

    public TaskSuggestionService(
            TaskSuggestionRepository repository,
            BranchInterpreterService interpreter,
            TaskService taskService,
            EventReplayService replayService
    ) {
        this.repository = repository;
        this.interpreter = interpreter;
        this.taskService = taskService;
        this.replayService = replayService;
    }

    public void createSuggestion(
            RepositoryEntity repositoryEntity,
            BranchEntity branch
    ) {
        // uma sugestão por branch: ignora se já existe (pendente ou aceita), p. ex. branch recriada
        if (repository.existsByBranch(branch)) {
            return;
        }

        String title =
                interpreter.generateTitle(
                        branch.getName()
                );

        TaskSuggestionEntity suggestion =
                new TaskSuggestionEntity();

        suggestion.setBranch(branch);

        suggestion.setRepository(repositoryEntity);

        suggestion.setSuggestedTitle(title);

        suggestion.setSuggestedType(interpreter.inferType(branch.getName()));

        suggestion.setStatus(TaskStatus.SUGGESTED);

        suggestion.setCreatedAt(LocalDateTime.now());

        repository.save(suggestion);
    }

    // Sugestões ainda não tratadas, só dos repositórios do usuário
    @Transactional(readOnly = true)
    public List<SuggestionResponse> listPending(String email) {
        return listByStatus(email, TaskStatus.SUGGESTED);
    }

    // status: SUGGESTED (pendentes), ACCEPTED (aceitas) ou REJECTED (rejeitadas). Mais recentes primeiro.
    @Transactional(readOnly = true)
    public List<SuggestionResponse> listByStatus(String email, TaskStatus status) {

        if (status != TaskStatus.SUGGESTED && status != TaskStatus.ACCEPTED && status != TaskStatus.REJECTED) {
            throw new BadRequestException("Status inválido: use SUGGESTED, ACCEPTED ou REJECTED");
        }

        return repository.findPendingByOwnerEmail(status, email).stream()
                .sorted(Comparator.comparing(TaskSuggestionEntity::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(s -> new SuggestionResponse(
                        s.getId(),
                        s.getSuggestedTitle(),
                        s.getSuggestedType(),
                        s.getStatus(),
                        s.getBranch().getName(),
                        s.getRepository().getName(),
                        s.getRepository().getId(),
                        s.getCreatedAt()
                ))
                .toList();
    }

    // Rejeitar descarta a sugestão. A branch não gera outra sugestão (já existe uma para ela).
    public void rejectSuggestion(UUID suggestionId) {

        TaskSuggestionEntity suggestion = repository.findById(suggestionId)
                .orElseThrow(ResourceNotFoundException::new);

        if (suggestion.getStatus() != TaskStatus.SUGGESTED) {
            throw new ConflictException("Esta sugestão já foi tratada");
        }

        suggestion.setStatus(TaskStatus.REJECTED);
        repository.save(suggestion);
    }

    public void acceptSuggestion(UUID suggestionId) {
        acceptSuggestion(suggestionId, null, null);
    }

    // titleOverride e typeOverride são opcionais: personalizam a tarefa já na criação
    public void acceptSuggestion(UUID suggestionId, String titleOverride, TaskType typeOverride) {

        TaskSuggestionEntity suggestion =
                repository
                        .findById(suggestionId)
                        .orElseThrow();

        // aceitar duas vezes criaria duas tarefas para a mesma branch
        if (suggestion.getStatus() != TaskStatus.SUGGESTED) {
            throw new ConflictException("Sugestão já foi aceita");
        }

        BranchEntity branch =
                suggestion.getBranch();

        taskService.createTask(
                branch.getId(),
                null,
                (titleOverride != null && !titleOverride.isBlank()) ? titleOverride : suggestion.getSuggestedTitle(),
                "Task criada via suggestion",
                typeOverride != null ? typeOverride : suggestion.getSuggestedType()
        );

        suggestion.setStatus(TaskStatus.ACCEPTED);

        repository.save(suggestion);

        // commits e PRs que chegaram antes da tarefa existir
        replayService.replayForBranch(branch);
    }


}