package com.gitexecute.gitexecute.exception;

// 401: o webhook não veio do GitHub (assinatura não confere).
public class InvalidSignatureException extends RuntimeException {
    public InvalidSignatureException() {
        super("Assinatura inválida");
    }
}
