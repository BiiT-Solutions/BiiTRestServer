package com.biit.server.security.rest.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidPasswordException extends LoggedHttpException {
    private static final long serialVersionUID = 7032994901678894370L;

    public InvalidPasswordException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.BAD_REQUEST);
    }

    public InvalidPasswordException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.WARNING, HttpStatus.BAD_REQUEST);
    }

    public InvalidPasswordException(Class<?> clazz) {
        this(clazz, "Invalid parameters");
    }

    public InvalidPasswordException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
