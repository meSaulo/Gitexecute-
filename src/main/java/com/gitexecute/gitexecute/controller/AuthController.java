package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.dto.request.LoginRequest;
import com.gitexecute.gitexecute.exception.InvalidCredentialsException;
import com.gitexecute.gitexecute.security.LoginRateLimiter;
import com.gitexecute.gitexecute.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final LoginRateLimiter limiter;

    public AuthController(AuthService authService, LoginRateLimiter limiter) {
        this.authService = authService;
        this.limiter = limiter;
    }

    @PostMapping("/login")
    public Map<String, String> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest http
    ) {

        String key = http.getRemoteAddr() + "|" + request.email().trim().toLowerCase();

        limiter.check(key);

        try {
            String token = authService.login(request.email(), request.password());
            limiter.success(key);
            return Map.of("token", token);

        } catch (InvalidCredentialsException e) {
            limiter.failure(key);
            throw e;
        }
    }
}
