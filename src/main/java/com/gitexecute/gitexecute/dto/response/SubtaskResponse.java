package com.gitexecute.gitexecute.dto.response;

import com.gitexecute.gitexecute.domain.enums.SubtaskStatus;
import com.gitexecute.gitexecute.entity.SubtaskEntity;

import java.util.UUID;

public record SubtaskResponse(
        UUID id,
        int number,
        String title,
        SubtaskStatus status
) {
    public static SubtaskResponse from(SubtaskEntity entity) {
        return new SubtaskResponse(
                entity.getId(),
                entity.getNumber() == null ? 0 : entity.getNumber(),
                entity.getTitle(),
                entity.getStatus()
        );
    }
}
