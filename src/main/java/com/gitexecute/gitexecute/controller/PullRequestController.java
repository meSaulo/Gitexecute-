package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.response.PullRequestDetailResponse;
import com.gitexecute.gitexecute.dto.response.PullRequestSummaryResponse;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.PullRequestService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pull-requests")
public class PullRequestController {

    private final PullRequestService service;
    private final AccessGuard guard;

    public PullRequestController(PullRequestService service, AccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }


    @GetMapping
    public List<PullRequestSummaryResponse> list(
            @RequestParam(required = false) UUID repositoryId,
            @RequestParam(required = false) String state,
            Principal principal
    ) {
        if (repositoryId != null) {
            guard.repository(repositoryId, principal.getName());
        }
        return service.list(principal.getName(), repositoryId, state);
    }

    // Um PR com a linha do tempo da branch
    @GetMapping("/{id}")
    public PullRequestDetailResponse detail(@PathVariable UUID id, Principal principal) {
        guard.pullRequest(id, principal.getName());
        return service.detail(id);
    }
}
