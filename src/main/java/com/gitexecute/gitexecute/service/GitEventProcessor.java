package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.repository.BranchRepository;
import com.gitexecute.gitexecute.repository.RepositoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Aplica um evento do Git às tarefas (push, pull_request, review, delete).
 * Não grava o evento: quem grava é o WebhookService. Por isso o
 * EventReplayService pode usar esta mesma classe para reaplicar eventos antigos.
 */
@Service
public class GitEventProcessor {

    private static final Logger log = LoggerFactory.getLogger(GitEventProcessor.class);
    private static final String HEADS = "refs/heads/";
    private static final Set<String> TASK_EVENTS =
            Set.of("push", "pull_request", "pull_request_review", "delete");

    private final TaskService taskService;
    private final BranchRepository branchRepository;
    private final RepositoryRepository repositoryRepository;

    public GitEventProcessor(
            TaskService taskService,
            BranchRepository branchRepository,
            RepositoryRepository repositoryRepository
    ) {
        this.taskService = taskService;
        this.branchRepository = branchRepository;
        this.repositoryRepository = repositoryRepository;
    }

    // eventos que mudam o status/checklist de uma tarefa
    public static boolean affectsTasks(String eventType) {
        return TASK_EVENTS.contains(eventType);
    }

    // nome da branch a que o evento se refere (null se não se aplica)
    public static String branchNameOf(String eventType, Map<String, Object> payload) {

        switch (eventType) {
            case "create", "delete":
                return "branch".equals(payload.get("ref_type"))
                        ? (String) payload.get("ref")
                        : null;

            case "push": {
                String ref = (String) payload.get("ref");
                return ref != null && ref.startsWith(HEADS)
                        ? ref.substring(HEADS.length())
                        : null;
            }

            case "pull_request", "pull_request_review":
                return (String) asMap(asMap(payload.get("pull_request")).get("head")).get("ref");

            default:
                return null;
        }
    }

    // quantos commits um push trouxe (null para os outros eventos)
    public static Integer commitCountOf(String eventType, Map<String, Object> payload) {
        return "push".equals(eventType) ? asList(payload.get("commits")).size() : null;
    }

    public void process(String eventType, Map<String, Object> payload) {

        switch (eventType) {
            case "delete" -> handleDelete(payload);
            case "push" -> handlePush(payload);
            case "pull_request" -> handlePullRequest(payload);
            case "pull_request_review" -> handleReview(payload);
            default -> log.debug("Evento ignorado: {}", eventType);
        }
    }

    private void handleDelete(Map<String, Object> payload) {

        String branchName = branchNameOf("delete", payload);
        BranchEntity branch = findBranch(payload, branchName);

        if (branch != null) {
            taskService.onBranchDeleted(branch);
        }
    }

    private void handlePush(Map<String, Object> payload) {

        String branchName = branchNameOf("push", payload);
        BranchEntity branch = findBranch(payload, branchName);

        if (branch == null) {
            return;
        }

        if (Boolean.TRUE.equals(payload.get("deleted"))) {
            taskService.onBranchDeleted(branch);
            return;
        }

        List<String> messages = asList(payload.get("commits")).stream()
                .map(commit -> (String) asMap(commit).get("message"))
                .toList();

        taskService.onCommits(branch, messages);
    }

    private void handlePullRequest(Map<String, Object> payload) {

        Map<String, Object> pr = asMap(payload.get("pull_request"));
        BranchEntity branch = findBranch(payload, branchNameOf("pull_request", payload));

        if (branch == null) {
            return;
        }

        taskService.onPullRequest(
                branch,
                ((Number) pr.get("number")).intValue(),
                (String) pr.get("title"),
                (String) pr.get("html_url"),
                (String) pr.get("state"),
                Boolean.TRUE.equals(pr.get("merged")),
                Boolean.TRUE.equals(pr.get("draft")),
                (String) payload.get("action")
        );
    }

    private void handleReview(Map<String, Object> payload) {

        Map<String, Object> pr = asMap(payload.get("pull_request"));
        Map<String, Object> review = asMap(payload.get("review"));
        BranchEntity branch = findBranch(payload, branchNameOf("pull_request_review", payload));

        if (branch == null) {
            return;
        }

        taskService.onReview(
                branch,
                ((Number) pr.get("number")).intValue(),
                (String) payload.get("action"),
                (String) review.get("state")
        );
    }

    // ---------- buscas ----------

    // sem log: usado para só descobrir o repositório
    public RepositoryEntity lookupRepository(Map<String, Object> payload) {

        Object id = asMap(payload.get("repository")).get("id");

        if (!(id instanceof Number number)) {
            return null;
        }

        return repositoryRepository
                .findByGithubRepositoryId(number.longValue())
                .filter(RepositoryEntity::isActive) // desconectado = ignorado
                .orElse(null);
    }

    private BranchEntity findBranch(Map<String, Object> payload, String branchName) {

        if (branchName == null) {
            return null;
        }

        RepositoryEntity repository = lookupRepository(payload);

        if (repository == null) {
            log.warn("Repositório não encontrado: {}",
                    asMap(payload.get("repository")).get("id"));
            return null;
        }

        BranchEntity branch = branchRepository
                .findByRepositoryAndName(repository, branchName)
                .orElse(null);

        if (branch == null) {
            log.debug("Branch não encontrada: {}", branchName);
        }

        return branch;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> asMap(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : Map.of();
    }

    @SuppressWarnings("unchecked")
    static List<Object> asList(Object value) {
        return value instanceof List ? (List<Object>) value : List.of();
    }
}
