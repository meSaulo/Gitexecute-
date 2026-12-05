package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Decide o que fazer com um evento já gravado: "create" registra a branch e gera a
 * sugestão de tarefa; o resto atualiza tarefas (GitEventProcessor).
 * Quem grava o evento é o WebhookReceiver; quem chama este método é o WebhookWorker.
 */
@Service
public class WebhookService {

    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    private final GitEventProcessor processor;
    private final BranchService branchService;
    private final TaskSuggestionService taskSuggestionService;
    private final TaskService taskService;
    private final ProtectedBranches protectedBranches;

    public WebhookService(
            GitEventProcessor processor,
            BranchService branchService,
            TaskSuggestionService taskSuggestionService,
            TaskService taskService,
            ProtectedBranches protectedBranches
    ) {
        this.processor = processor;
        this.branchService = branchService;
        this.taskSuggestionService = taskSuggestionService;
        this.taskService = taskService;
        this.protectedBranches = protectedBranches;
    }

    public void dispatch(String eventType, Map<String, Object> payload) {

        if ("create".equals(eventType)) {
            handleCreateEvent(payload);
            return;
        }

        processor.process(eventType, payload);
    }

    private void handleCreateEvent(Map<String, Object> payload) {

        if (!"branch".equals(payload.get("ref_type"))) {
            return;
        }

        RepositoryEntity repository = processor.lookupRepository(payload);

        if (repository == null) {
            log.warn("Repositório não encontrado ou desconectado");
            return;
        }

        String branchName = (String) payload.get("ref");

        // main, develop etc. não são trabalho: nem sugestão nem registro
        if (protectedBranches.isProtected(branchName)) {
            log.debug("Branch protegida ignorada: {}", branchName);
            return;
        }

        BranchEntity branch = branchService.createBranch(repository, branchName);

        // branch apagada e recriada: a tarefa antiga volta a valer
        taskService.onBranchRestored(branch);

        // não duplica: ignora se a branch já tem sugestão ou tarefa
        taskSuggestionService.createSuggestion(repository, branch);
    }
}
