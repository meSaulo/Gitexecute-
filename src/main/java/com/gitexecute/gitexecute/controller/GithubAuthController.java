package com.gitexecute.gitexecute.controller;

import com.gitexecute.gitexecute.exception.InvalidCredentialsException;

import com.gitexecute.gitexecute.exception.ResourceNotFoundException;

import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.entity.UserIntegrationEntity;
import com.gitexecute.gitexecute.repository.UserIntegrationRepository;
import com.gitexecute.gitexecute.repository.UserRepository;
import com.gitexecute.gitexecute.service.GithubService;
import com.gitexecute.gitexecute.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/oauth/github")
public class GithubAuthController {

    private final GithubService githubService;
    private final UserIntegrationRepository integrationRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Value("${github.client-id}")
    private String clientId;

    @Value("${github.redirect-uri}")
    private String redirectUri;

    public GithubAuthController(
            GithubService githubService,
            UserIntegrationRepository integrationRepository,
            UserRepository userRepository,
            JwtService jwtService
    ) {
        this.githubService = githubService;
        this.integrationRepository = integrationRepository;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @GetMapping("/connect")
    public String connect(
            @RequestHeader("Authorization") String authHeader
    ) {

        String jwt = authHeader.replace("Bearer ", "");

        if (!jwtService.isValid(jwt)) {
            throw new InvalidCredentialsException();
        }

        return "https://github.com/login/oauth/authorize" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&scope=repo" +
                "&state=" + jwt;
    }


    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam String code,
            @RequestParam String state
    ) {

        String email = jwtService.getEmail(state);

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException());

        String githubToken = githubService.getAccessToken(code);


        UserIntegrationEntity integration = integrationRepository
                .findByUserIdAndProvider(user.getId(), "github")
                .orElseGet(UserIntegrationEntity::new);

        integration.setProvider("github");
        integration.setAccessToken(githubToken);
        integration.setGithubLogin(githubService.fetchLogin(githubToken));
        integration.setCreatedAt(LocalDateTime.now());
        integration.setUser(user);

        integrationRepository.save(integration);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontendUrl + "/?github=connected"))
                .build();
    }
}