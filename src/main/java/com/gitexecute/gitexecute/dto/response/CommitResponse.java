package com.gitexecute.gitexecute.dto.response;

import java.time.LocalDateTime;

public record CommitResponse(String sha, String message, String author, String url, LocalDateTime committedAt) {}
