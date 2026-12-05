package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.domain.enums.TaskType;
import com.gitexecute.gitexecute.dto.response.DashboardResponse;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService service;
    private final AccessGuard guard;

    public DashboardController(DashboardService service, AccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }


    @GetMapping
    public DashboardResponse dashboard(
            @RequestParam(required = false) UUID repositoryId,
            @RequestParam(required = false) TaskType type,
            @RequestParam(defaultValue = "false") boolean includeProtected,
            Principal principal
    ) {
        if (repositoryId != null) {
            guard.repository(repositoryId, principal.getName());
        }

        return service.build(principal.getName(), repositoryId, type, includeProtected);
    }
}
