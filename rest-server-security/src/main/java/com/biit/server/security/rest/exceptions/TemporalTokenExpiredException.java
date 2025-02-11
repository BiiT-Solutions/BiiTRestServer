package com.biit.server.security.rest.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.exceptions.InvalidRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class TemporalTokenExpiredException extends InvalidRequestException {

    @Serial
    private static final long serialVersionUID = -899870061702800763L;

    public TemporalTokenExpiredException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type);
    }

    public TemporalTokenExpiredException(Class<?> clazz, String message) {
        super(clazz, message);
    }

    public TemporalTokenExpiredException(Class<?> clazz) {
        this(clazz, "Token has expired!");
    }

    public TemporalTokenExpiredException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
