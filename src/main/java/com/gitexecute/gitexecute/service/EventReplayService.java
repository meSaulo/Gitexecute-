package com.gitexecute.gitexecute.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.entity.WebhookEventEntity;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.TaskRepository;
import com.gitexecute.gitexecute.repository.WebhookEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * Reaplica os eventos guardados de uma branch, do mais antigo para o mais novo.
 * Resolve o caso de commits e PRs que chegaram ANTES da tarefa (ou do item do
 * checklist) existir: eles ficaram guardados em webhook_events e agora são reaplicados.
 *
 * Reaplicar é seguro: um "done #2" repetido continua DONE, e o PR é atualizado
 * pelo número. Atenção: se alguém reabriu um item na mão, o reprocessamento
 * pode marcá-lo como DONE de novo.
 */
@Service
public class EventReplayService {

    private static final Logger log = LoggerFactory.getLogger(EventReplayService.class);

    private final WebhookEventRepository events;
    private final GitEventProcessor processor;
    private final TaskRepository tasks;
    private final ObjectMapper objectMapper;

    public EventReplayService(
            WebhookEventRepository events,
            GitEventProcessor processor,
            TaskRepository tasks,
            ObjectMapper objectMapper
    ) {
        this.events = events;
        this.processor = processor;
        this.tasks = tasks;
        this.objectMapper = objectMapper;
    }

    public int replayForTask(UUID taskId) {

        TaskEntity task = tasks.findById(taskId)
                .orElseThrow(ResourceNotFoundException::new);

        return replayForBranch(task.getBranch());
    }

    // devolve quantos eventos foram reaplicados
    public int replayForBranch(BranchEntity branch) {

        int replayed = 0;

        for (WebhookEventEntity event : events.findByRepositoryAndBranchNameOrderByCreatedAtAsc(
                branch.getRepository(), branch.getName())) {

            if (!GitEventProcessor.affectsTasks(event.getEventType())) {
                continue; // "create" não é reaplicado (geraria outra sugestão)
            }

            try {

                Map<String, Object> payload = objectMapper.readValue(
                        event.getPayload(),
                        new TypeReference<Map<String, Object>>() {}
                );

                processor.process(event.getEventType(), payload);
                replayed++;

            } catch (Exception e) {

                log.error("Falha ao reaplicar evento {}: {}", event.getId(), e.getMessage());
            }
        }

        return replayed;
    }
}
