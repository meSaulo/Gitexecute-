package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.exception.ConflictException;

import com.gitexecute.gitexecute.exception.BadRequestException;

import com.gitexecute.gitexecute.domain.enums.TaskType;

import com.gitexecute.gitexecute.exception.ResourceNotFoundException;

import com.gitexecute.gitexecute.domain.enums.ReviewState;
import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.domain.model.Task;
import com.gitexecute.gitexecute.domain.rules.TaskStatusCalculator;
import com.gitexecute.gitexecute.domain.rules.TaskStatusCalculator.PullRequestInfo;
import com.gitexecute.gitexecute.dto.response.ChecklistResponse;
import com.gitexecute.gitexecute.dto.response.PullRequestResponse;
import com.gitexecute.gitexecute.dto.response.TaskCardResponse;
import com.gitexecute.gitexecute.dto.response.TaskDetailResponse;
import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.PullRequestEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.mapper.TaskMapper;
import com.gitexecute.gitexecute.repository.BranchRepository;
import com.gitexecute.gitexecute.repository.PullRequestRepository;
import com.gitexecute.gitexecute.repository.TaskRepository;
import com.gitexecute.gitexecute.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final PullRequestRepository pullRequestRepository;
    private final SubtaskService subtaskService;

    public TaskService(TaskRepository taskRepository,
                       BranchRepository branchRepository,
                       UserRepository userRepository,
                       PullRequestRepository pullRequestRepository,
                       SubtaskService subtaskService) {
        this.taskRepository = taskRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.subtaskService = subtaskService;
    }

    public UUID createTask(UUID branchId, UUID userId, String title, String description) {
        return createTask(branchId, userId, title, description, null);
    }

    public UUID createTask(UUID branchId, UUID userId, String title, String description, TaskType type) {

        String cleanTitle = normalizeTitle(title);

        BranchEntity branch = branchRepository.findById(branchId)
                .orElseThrow(ResourceNotFoundException::new);

        // duas tarefas na mesma branch quebrariam os eventos dela (a busca espera uma só)
        if (taskRepository.findByBranch(branch).isPresent()) {
            throw new ConflictException("Já existe uma tarefa para esta branch");
        }

        // acceptSuggestion não informa usuário: usa o dono do repositório
        UserEntity user = userId != null
                ? userRepository.findById(userId).orElseThrow(ResourceNotFoundException::new)
                : branch.getRepository().getUser();

        Task task = new Task();
        task.setTitle(cleanTitle);
        task.setDescription(description);
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.validate();

        TaskEntity entity = TaskMapper.toEntity(task, branch, user);
        entity.setType(type != null ? type : TaskType.fromBranch(branch.getName()));

        entity.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(entity);

        return entity.getId();
    }

    // Título limpo: sem espaços nas pontas, não vazio, até 150 caracteres
    public static String normalizeTitle(String title) {
        String clean = title == null ? "" : title.trim();
        if (clean.isEmpty()) {
            throw new BadRequestException("O título não pode ficar em branco");
        }
        if (clean.length() > 150) {
            throw new BadRequestException("O título pode ter no máximo 150 caracteres");
        }
        return clean;
    }

    // Personalizar a tarefa: título e/ou tipo (os eventos do Git nunca mexem nesses campos)
    @Transactional
    public TaskDetailResponse update(UUID taskId, String title, TaskType type) {

        if (title == null && type == null) {
            throw new BadRequestException("Informe o título e/ou o tipo");
        }

        TaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(ResourceNotFoundException::new);

        if (title != null) {
            task.setTitle(normalizeTitle(title));
        }
        if (type != null) {
            task.setType(type);
        }

        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);

        return getDetail(taskId);
    }

    public List<TaskEntity> listByBranch(UUID branchId) {
        return taskRepository.findByBranchId(branchId);
    }

    // Tarefas do usuário logado, já com progresso e PR (alimenta o painel)
    @Transactional(readOnly = true)
    public List<TaskCardResponse> listForUser(String email) {

        return taskRepository.findActiveByOwnerEmail(email).stream()
                .map(task -> {

                    ChecklistResponse checklist = subtaskService.checklist(task.getId());

                    PullRequestEntity pr = pullRequestRepository
                            .findFirstByTaskOrderByNumberDesc(task)
                            .orElse(null);

                    return new TaskCardResponse(
                            task.getId(),
                            task.getTitle(),
                            task.getType(),
                            task.getStatus(),
                            task.getBranch().getName(),
                            task.getBranch().getRepository().getName(),
                            task.getBranch().getRepository().getId(),
                            checklist.done(),
                            checklist.total(),
                            checklist.percent(),
                            pr == null ? null : pr.getNumber(),
                            pr == null ? null : pr.getUrl(),
                            task.getCreatedAt(),
                            task.getUpdatedAt()
                    );
                })
                .toList();
    }

    // Detalhe da tarefa: status, PR mais recente e checklist
    @Transactional(readOnly = true)
    public TaskDetailResponse getDetail(UUID taskId) {

        TaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException());

        PullRequestResponse pullRequest = pullRequestRepository
                .findFirstByTaskOrderByNumberDesc(task)
                .map(pr -> new PullRequestResponse(
                        pr.getNumber(),
                        pr.getUrl(),
                        pr.getStatus(),
                        pr.isMerged(),
                        pr.isDraft(),
                        pr.getReviewState()
                ))
                .orElse(null);

        return new TaskDetailResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getType(),
                task.getStatus(),
                task.getBranch().getName(),
                task.getBranch().getRepository().getName(),
                task.getBranch().getRepository().getId(),
                pullRequest,
                subtaskService.checklist(taskId),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    // ---------------------------------------------------------------
    // Eventos vindos do Git. Todos terminam em refreshStatus().
    // ---------------------------------------------------------------

    // push: lê os commits (checklist) e, se havia "mudanças solicitadas",
    // a tarefa volta para review.
    @Transactional
    public void onCommits(BranchEntity branch, List<String> messages) {

        onBranchRestored(branch); // um push prova que a branch existe (recriada depois de apagada)

        TaskEntity task = findTask(branch);

        if (task == null) {
            return;
        }

        for (String message : messages) {
            subtaskService.applyCommit(task, message);
        }

        resetChangesRequested(task);

        refreshStatus(task);
    }

    @Transactional
    public void onPullRequest(
            BranchEntity branch,
            int number,
            String title,
            String url,
            String state,
            boolean merged,
            boolean draft,
            String action
    ) {

        TaskEntity task = findTask(branch);

        if (task == null) {
            return;
        }

        PullRequestEntity pr = pullRequestRepository
                .findByTaskAndNumber(task, number)
                .orElseGet(() -> {
                    PullRequestEntity created = new PullRequestEntity();
                    created.setTask(task);
                    created.setNumber(number);
                    created.setReviewState(ReviewState.NONE);
                    created.setCreatedAt(LocalDateTime.now());
                    return created;
                });

        pr.setTitle(title);
        pr.setUrl(url);
        pr.setStatus(state);
        pr.setMerged(merged);
        pr.setDraft(draft);

        if ("reopened".equals(action)) {
            pr.setReviewState(ReviewState.NONE);
        }

        // commits novos no PR depois de "mudanças solicitadas"
        if ("synchronize".equals(action)
                && pr.getReviewState() == ReviewState.CHANGES_REQUESTED) {
            pr.setReviewState(ReviewState.NONE);
        }

        pr.setUpdatedAt(LocalDateTime.now());
        pullRequestRepository.save(pr);

        refreshStatus(task);
    }

    // pull_request_review: action "submitted" (approved/changes_requested) ou "dismissed"
    @Transactional
    public void onReview(
            BranchEntity branch,
            int prNumber,
            String action,
            String reviewState
    ) {

        TaskEntity task = findTask(branch);

        if (task == null) {
            return;
        }

        PullRequestEntity pr = pullRequestRepository
                .findByTaskAndNumber(task, prNumber)
                .orElse(null);

        if (pr == null) {
            return;
        }

        if ("dismissed".equals(action)) {
            pr.setReviewState(ReviewState.NONE);

        } else if ("submitted".equals(action)) {

            if ("approved".equalsIgnoreCase(reviewState)) {
                pr.setReviewState(ReviewState.APPROVED);

            } else if ("changes_requested".equalsIgnoreCase(reviewState)) {
                pr.setReviewState(ReviewState.CHANGES_REQUESTED);

            } else {
                return; // "commented" não muda o status
            }
        } else {
            return;
        }

        pr.setUpdatedAt(LocalDateTime.now());
        pullRequestRepository.save(pr);

        refreshStatus(task);
    }

    // Branch apagada e criada de novo com o mesmo nome: volta a valer (a tarefa deixa de ficar cancelada)
    @Transactional
    public void onBranchRestored(BranchEntity branch) {

        if (!branch.isDeleted()) {
            return;
        }

        branch.setDeleted(false);
        branchRepository.save(branch);

        TaskEntity task = findTask(branch);

        if (task != null) {
            refreshStatus(task);
        }
    }

    @Transactional
    public void onBranchDeleted(BranchEntity branch) {

        branch.setDeleted(true);
        branchRepository.save(branch);

        TaskEntity task = findTask(branch);

        if (task != null) {
            refreshStatus(task);
        }
    }

    // ---------------------------------------------------------------

    private TaskEntity findTask(BranchEntity branch) {
        return taskRepository.findByBranch(branch).orElse(null);
    }

    private void resetChangesRequested(TaskEntity task) {

        pullRequestRepository
                .findFirstByTaskOrderByNumberDesc(task)
                .filter(pr -> "open".equalsIgnoreCase(pr.getStatus()))
                .filter(pr -> pr.getReviewState() == ReviewState.CHANGES_REQUESTED)
                .ifPresent(pr -> {
                    pr.setReviewState(ReviewState.NONE);
                    pullRequestRepository.save(pr);
                });
    }

    // Recalcula o status a partir do estado atual (branch + PR mais recente).
    private void refreshStatus(TaskEntity task) {

        PullRequestInfo info = pullRequestRepository
                .findFirstByTaskOrderByNumberDesc(task)
                .map(pr -> new PullRequestInfo(
                        !"closed".equalsIgnoreCase(pr.getStatus()),
                        pr.isMerged(),
                        pr.isDraft(),
                        pr.getReviewState()
                ))
                .orElse(null);

        TaskStatus newStatus = TaskStatusCalculator.calculate(
                task.getBranch().isDeleted(),
                info
        );

        if (task.getStatus() != newStatus) {
            task.setStatus(newStatus);
            task.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(task);
        }
    }
}
