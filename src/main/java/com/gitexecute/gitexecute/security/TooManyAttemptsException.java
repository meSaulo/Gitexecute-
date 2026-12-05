package com.gitexecute.gitexecute.security;

// 429
public class TooManyAttemptsException extends RuntimeException {
    public TooManyAttemptsException() {
        super("Muitas tentativas. Tente novamente em alguns minutos.");
    }
}
