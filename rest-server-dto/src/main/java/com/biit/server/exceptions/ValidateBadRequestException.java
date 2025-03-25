package com.biit.server.exceptions;


import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedException;
import org.springframework.http.HttpStatus;

import java.io.Serial;

public class ValidateBadRequestException extends LoggedException {

    @Serial
    private static final long serialVersionUID = -6133712323086191802L;

    public ValidateBadRequestException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.NOT_FOUND);
    }

    public ValidateBadRequestException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.WARNING, HttpStatus.NOT_FOUND);
    }

    public ValidateBadRequestException(Class<?> clazz) {
        this(clazz, "Invalid!");
    }

    public ValidateBadRequestException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
