package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.response.MeResponse;
import com.gitexecute.gitexecute.service.ProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MeController {

    private final ProfileService service;

    public MeController(ProfileService service) {
        this.service = service;
    }


    @GetMapping("/users/me")
    public MeResponse me(Principal principal) {
        return service.me(principal.getName());
    }
}
