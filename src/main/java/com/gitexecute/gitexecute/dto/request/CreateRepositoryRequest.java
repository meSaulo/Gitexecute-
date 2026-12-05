package com.gitexecute.gitexecute.dto.request;


import java.util.UUID;

public record CreateRepositoryRequest(
        UUID userId,
        String name,
        String externalId,
        String provider,
        String url
) {}