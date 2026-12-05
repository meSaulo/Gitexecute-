package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.service.AccessGuard;
import com.gitexecute.gitexecute.service.BranchService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/branches")
public class BranchController {

    private final BranchService service;
    private final AccessGuard guard;

    public BranchController(BranchService service, AccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }


    @GetMapping("/repository/{repositoryId}")
    public List<BranchEntity> list(@PathVariable UUID repositoryId, Principal principal) {
        guard.repository(repositoryId, principal.getName());
        return service.listByRepository(repositoryId);
    }
}
