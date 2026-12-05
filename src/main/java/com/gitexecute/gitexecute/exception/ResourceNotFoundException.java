package com.gitexecute.gitexecute.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Devolve 404. Também é usada quando o recurso existe mas é de outro usuário,
// para não revelar que ele existe.
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException() {
        super("Recurso não encontrado");
    }
}
