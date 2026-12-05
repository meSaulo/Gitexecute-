package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.request.CreateUserRequest;
import com.gitexecute.gitexecute.dto.response.UserResponse;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gitexecute.gitexecute.service.UserService;

import java.net.URI;
import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UUID> create(
            @Valid @RequestBody CreateUserRequest request) {

        UUID id = service.createUser(
                request.name(),
                request.email(),
                request.password()
        );

        return ResponseEntity
                .created(URI.create("/users/" + id))
                .body(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(
            @PathVariable UUID id,
            Principal principal) {

        UserResponse user = service.findById(id);


        if (!user.email().equalsIgnoreCase(principal.getName())) {
            throw new ResourceNotFoundException();
        }

        return ResponseEntity.ok(user);
    }
}