package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.response.TimelineEventResponse;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.ActivityService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    private final ActivityService service;
    private final AccessGuard guard;

    public ActivityController(ActivityService service, AccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }


    @GetMapping
    public List<TimelineEventResponse> recent(
            @RequestParam(required = false) UUID repositoryId,
            @RequestParam(defaultValue = "10") int limit,
            Principal principal
    ) {
        if (repositoryId != null) {
            guard.repository(repositoryId, principal.getName());
        }
        return service.recent(principal.getName(), repositoryId, limit);
    }
}
