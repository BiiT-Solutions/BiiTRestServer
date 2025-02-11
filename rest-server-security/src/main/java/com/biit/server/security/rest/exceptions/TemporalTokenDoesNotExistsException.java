package com.biit.server.security.rest.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class TemporalTokenDoesNotExistsException extends LoggedHttpException {

    @Serial
    private static final long serialVersionUID = 5114334832884622859L;

    public TemporalTokenDoesNotExistsException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.NOT_FOUND);
    }

    public TemporalTokenDoesNotExistsException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.WARNING, HttpStatus.NOT_FOUND);
    }

    public TemporalTokenDoesNotExistsException(Class<?> clazz) {
        this(clazz, "Token not found");
    }

    public TemporalTokenDoesNotExistsException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
