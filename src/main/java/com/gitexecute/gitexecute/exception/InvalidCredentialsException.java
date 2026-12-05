package com.gitexecute.gitexecute.exception;

// 401. Mesma mensagem para "e-mail não existe" e "senha errada", para não revelar quais e-mails existem.
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("E-mail ou senha inválidos");
    }
}
