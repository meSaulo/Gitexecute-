package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.dto.request.AcceptSuggestionRequest;
import com.gitexecute.gitexecute.dto.response.SuggestionResponse;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.TaskSuggestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/task-suggestions")
public class TaskSuggestionController {

    private final TaskSuggestionService taskSuggestionService;
    private final AccessGuard guard;

    public TaskSuggestionController(TaskSuggestionService taskSuggestionService, AccessGuard guard) {
        this.taskSuggestionService = taskSuggestionService;
        this.guard = guard;
    }


    @GetMapping
    public List<SuggestionResponse> list(
            @RequestParam(defaultValue = "SUGGESTED") TaskStatus status,
            Principal principal
    ) {
        return taskSuggestionService.listByStatus(principal.getName(), status);
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<Void> acceptSuggestion(
            @PathVariable UUID id,
            @RequestBody(required = false) AcceptSuggestionRequest body,   // opcional
            Principal principal
    ) {
        guard.suggestion(id, principal.getName());

        taskSuggestionService.acceptSuggestion(
                id,
                body == null ? null : body.title(),
                body == null ? null : body.type()
        );

        return ResponseEntity.ok().build();
    }


    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> rejectSuggestion(@PathVariable UUID id, Principal principal) {

        guard.suggestion(id, principal.getName());

        taskSuggestionService.rejectSuggestion(id);

        return ResponseEntity.noContent().build();
    }
}
