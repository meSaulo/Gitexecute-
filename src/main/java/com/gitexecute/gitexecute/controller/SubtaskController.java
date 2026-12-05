package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.request.CreateSubtaskRequest;
import com.gitexecute.gitexecute.dto.request.UpdateSubtaskStatusRequest;
import com.gitexecute.gitexecute.dto.response.ChecklistResponse;
import com.gitexecute.gitexecute.dto.response.SubtaskResponse;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.EventReplayService;
import com.gitexecute.gitexecute.service.SubtaskService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
public class SubtaskController {

    private final SubtaskService service;
    private final AccessGuard guard;
    private final EventReplayService replay;

    public SubtaskController(SubtaskService service, AccessGuard guard, EventReplayService replay) {
        this.service = service;
        this.guard = guard;
        this.replay = replay;
    }


    @PostMapping("/tasks/{taskId}/subtasks")
    public SubtaskResponse create(
            @PathVariable UUID taskId,
            @RequestBody CreateSubtaskRequest request,
            Principal principal
    ) {
        guard.task(taskId, principal.getName());

        SubtaskResponse created = SubtaskResponse.from(
                service.create(taskId, request.title())
        );

        // commits antigos com "done #N" já podem valer para o item novo
        replay.replayForTask(taskId);

        return created;
    }

    // Checklist + progresso (done / total / percent)
    @GetMapping("/tasks/{taskId}/subtasks")
    public ChecklistResponse checklist(@PathVariable UUID taskId, Principal principal) {
        guard.task(taskId, principal.getName());
        return service.checklist(taskId);
    }

    // Ajuste manual de um item
    @PatchMapping("/subtasks/{id}/status")
    public SubtaskResponse updateStatus(
            @PathVariable UUID id,
            @RequestBody UpdateSubtaskStatusRequest request,
            Principal principal
    ) {
        guard.subtask(id, principal.getName());

        return SubtaskResponse.from(
                service.updateStatus(id, request.status())
        );
    }
}
