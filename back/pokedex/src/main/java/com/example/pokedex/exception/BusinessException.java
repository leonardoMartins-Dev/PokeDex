package com.example.pokedex.exception;

import org.springframework.http.HttpStatus;

/** Erro de regra de negócio (ID repetido, tipo inexistente...), com o status HTTP a devolver. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
