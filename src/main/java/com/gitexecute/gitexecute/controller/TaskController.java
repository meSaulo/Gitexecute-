package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.response.TaskTimelineResponse;

import com.gitexecute.gitexecute.service.TimelineService;

import com.gitexecute.gitexecute.dto.request.UpdateTaskRequest;

import com.gitexecute.gitexecute.dto.request.CreateTaskRequest;
import com.gitexecute.gitexecute.dto.response.TaskCardResponse;
import com.gitexecute.gitexecute.dto.response.TaskDetailResponse;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.EventReplayService;
import com.gitexecute.gitexecute.service.TaskService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;
    private final AccessGuard guard;
    private final EventReplayService replay;
    private final TimelineService timeline;

    public TaskController(TaskService service, AccessGuard guard, EventReplayService replay, TimelineService timeline) {
        this.service = service;
        this.guard = guard;
        this.replay = replay;
        this.timeline = timeline;
    }


    @GetMapping
    public List<TaskCardResponse> listMine(Principal principal) {
        return service.listForUser(principal.getName());
    }


    @PostMapping
    public UUID create(@RequestBody CreateTaskRequest request, Principal principal) {


        guard.branch(request.branchId(), principal.getName());


        return service.createTask(
                request.branchId(),
                null,
                request.title(),
                request.description(),
                request.type()
        );
    }

    // 🔍 Detalhe da task (status, PR e checklist)
    @GetMapping("/{id}")
    public TaskDetailResponse detail(@PathVariable UUID id, Principal principal) {
        guard.task(id, principal.getName());
        return service.getDetail(id);
    }

    // 🕘 Histórico da tarefa: eventos do GitHub e commits (só do que o sistema recebeu depois de conectado)
    @GetMapping("/{id}/timeline")
    public TaskTimelineResponse timeline(@PathVariable UUID id, Principal principal) {
        TaskEntity task = guard.task(id, principal.getName());
        return timeline.forBranch(task.getBranch().getRepository(), task.getBranch());
    }

    // 🔍 Listar por branch
    @GetMapping("/branch/{branchId}")
    public List<TaskEntity> list(@PathVariable UUID branchId, Principal principal) {
        guard.branch(branchId, principal.getName());
        return service.listByBranch(branchId);
    }

    // ✏️ Personalizar: título e/ou tipo (envie só o que quer mudar)
    @PatchMapping("/{id}")
    public TaskDetailResponse update(
            @PathVariable UUID id,
            @RequestBody UpdateTaskRequest request,
            Principal principal
    ) {
        guard.task(id, principal.getName());
        return service.update(id, request.title(), request.type());
    }

    // 🔁 Reaplica os eventos guardados da branch (commits/PRs que chegaram cedo demais)
    @PostMapping("/{id}/reprocess")
    public Map<String, Integer> reprocess(@PathVariable UUID id, Principal principal) {
        guard.task(id, principal.getName());
        return Map.of("eventosReprocessados", replay.replayForTask(id));
    }
}
