package com.biit.server.exceptions;

import com.biit.logger.ExceptionType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(value = HttpStatus.LOCKED)
public class UserExpiredException extends InvalidJwtException {
    @Serial
    private static final long serialVersionUID = 7132994921678894371L;

    public UserExpiredException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.INFO, HttpStatus.LOCKED);
    }

    public UserExpiredException(Class<?> clazz, String message, Throwable ex) {
        super(clazz, message, ex);
    }
}
