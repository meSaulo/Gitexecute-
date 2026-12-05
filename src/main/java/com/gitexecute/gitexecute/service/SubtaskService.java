package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.exception.ResourceNotFoundException;

import com.gitexecute.gitexecute.domain.enums.SubtaskStatus;
import com.gitexecute.gitexecute.domain.rules.CommitMessageParser;
import com.gitexecute.gitexecute.domain.rules.CommitMessageParser.Reference;
import com.gitexecute.gitexecute.dto.response.ChecklistResponse;
import com.gitexecute.gitexecute.dto.response.SubtaskResponse;
import com.gitexecute.gitexecute.entity.SubtaskEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.repository.SubtaskRepository;
import com.gitexecute.gitexecute.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SubtaskService {

    private final SubtaskRepository subtaskRepository;
    private final TaskRepository taskRepository;

    public SubtaskService(
            SubtaskRepository subtaskRepository,
            TaskRepository taskRepository
    ) {
        this.subtaskRepository = subtaskRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public SubtaskEntity create(UUID taskId, String title) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Título obrigatório");
        }

        TaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException());

        // próximo #N da tarefa (nunca reaproveita número de subtarefa apagada)
        int next = subtaskRepository.findByTaskIdOrderByNumberAsc(taskId).stream()
                .map(SubtaskEntity::getNumber)
                .filter(n -> n != null)
                .max(Integer::compare)
                .orElse(0) + 1;

        SubtaskEntity subtask = new SubtaskEntity();
        subtask.setTask(task);
        subtask.setNumber(next);
        subtask.setTitle(title.trim());
        subtask.setStatus(SubtaskStatus.PENDING);
        subtask.setCreatedAt(LocalDateTime.now());

        touch(task);

        return subtaskRepository.save(subtask);
    }

    @Transactional(readOnly = true)
    public ChecklistResponse checklist(UUID taskId) {

        List<SubtaskResponse> items =
                subtaskRepository.findByTaskIdOrderByNumberAsc(taskId).stream()
                        .map(SubtaskResponse::from)
                        .toList();

        int total = items.size();
        int done = (int) items.stream()
                .filter(i -> i.status() == SubtaskStatus.DONE)
                .count();
        int percent = total == 0 ? 0 : Math.round(done * 100f / total);

        return new ChecklistResponse(done, total, percent, items);
    }

    // Ajuste manual pelo painel (corrige erros da automação)
    @Transactional
    public SubtaskEntity updateStatus(UUID subtaskId, SubtaskStatus status) {

        if (status == null) {
            throw new IllegalArgumentException("Status obrigatório");
        }

        SubtaskEntity subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException());

        subtask.setStatus(status);

        touch(subtask.getTask());

        return subtaskRepository.save(subtask);
    }

    // Chamado a cada commit recebido no push.
    //   "done #2" -> DONE      "ref #2"/"#2" -> IN_PROGRESS (se estava PENDING)
    //   "wip" sem número -> ignorado
    @Transactional
    public void applyCommit(TaskEntity task, String message) {

        for (Reference ref : CommitMessageParser.parse(message)) {

            subtaskRepository
                    .findByTaskAndNumber(task, ref.number())
                    .ifPresent(subtask -> {

                        if (ref.action() == CommitMessageParser.Action.DONE) {
                            subtask.setStatus(SubtaskStatus.DONE);

                        } else if (subtask.getStatus() == SubtaskStatus.PENDING) {
                            subtask.setStatus(SubtaskStatus.IN_PROGRESS);
                        }
                        // nunca "rebaixa" uma subtarefa já concluída

                        subtaskRepository.save(subtask);
                        touch(task);
                    });
        }
    }

    // registra que a tarefa mudou (aparece como "atualizada" no painel)
    private void touch(TaskEntity task) {
        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);
    }
}
