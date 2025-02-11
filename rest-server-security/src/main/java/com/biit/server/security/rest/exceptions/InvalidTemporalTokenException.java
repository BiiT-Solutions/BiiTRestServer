package com.biit.server.security.rest.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class InvalidTemporalTokenException extends LoggedHttpException {

    @Serial
    private static final long serialVersionUID = 2396643272680204888L;

    public InvalidTemporalTokenException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.FORBIDDEN);
    }

    public InvalidTemporalTokenException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.WARNING, HttpStatus.FORBIDDEN);
    }

    public InvalidTemporalTokenException(Class<?> clazz) {
        this(clazz, "Token has expired!");
    }

    public InvalidTemporalTokenException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
