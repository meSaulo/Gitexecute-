package com.gitexecute.gitexecute.exception;

// 502: falha ao falar com um serviço externo (GitHub).
public class ExternalServiceException extends RuntimeException {
    public ExternalServiceException(String message) {
        super(message);
    }
}
