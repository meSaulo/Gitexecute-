package com.gitexecute.gitexecute.controller;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.http.ResponseEntity;

import java.security.Principal;

import com.gitexecute.gitexecute.service.AccessGuard;

import com.gitexecute.gitexecute.dto.request.SelectRepositoryRequest;
import com.gitexecute.gitexecute.dto.response.RepositoryResponseDTO;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.service.RepositoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/repositories")
public class RepositoryController {

    private final RepositoryService service;
    private final AccessGuard guard;

    public RepositoryController(RepositoryService service, AccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }

    @GetMapping("/available")
    public List<Map<String, Object>> available(
            @RequestHeader("Authorization") String authHeader
    ) {
        return service.getAvailableRepositories(authHeader);
    }

    @PostMapping("/select")
    public UUID select(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody SelectRepositoryRequest request
    ) {
        return service.selectRepository(
                authHeader,
                request.externalId()
        );
    }

    @GetMapping
    public List<RepositoryResponseDTO> myRepositories(
            @RequestHeader("Authorization") String authHeader
    ) {
        return service.getMyRepositories(authHeader);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> disconnect(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean force,
            Principal principal
    ) {
        guard.repository(id, principal.getName());

        service.disconnect(id, principal.getName(), force);

        return ResponseEntity.noContent().build();
    }
}
