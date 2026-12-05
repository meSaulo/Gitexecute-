package com.gitexecute.gitexecute.dto.response;

import java.util.UUID;

public record RepositoryResponseDTO(
        UUID id,
        String name,
        String externalId,
        String provider,
        String url
) {}