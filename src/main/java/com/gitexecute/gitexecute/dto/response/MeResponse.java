package com.gitexecute.gitexecute.dto.response;

import java.util.UUID;

public record MeResponse(UUID id, String name, String email, boolean githubConnected, String githubLogin) {}
