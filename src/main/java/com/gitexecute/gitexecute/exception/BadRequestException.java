package com.gitexecute.gitexecute.exception;

// 400 com a mensagem visível ao usuário (ex.: "O título não pode ficar em branco")
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
