package com.biit.server.exceptions;


import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedException;
import org.springframework.http.HttpStatus;

import java.io.Serial;

public class UnexpectedValueException extends LoggedException {

    @Serial
    private static final long serialVersionUID = -8736448070884620862L;

    public UnexpectedValueException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.NOT_FOUND);
    }

    public UnexpectedValueException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.WARNING, HttpStatus.NOT_FOUND);
    }

    public UnexpectedValueException(Class<?> clazz, String message, Throwable e) {
        super(clazz, message, e, ExceptionType.WARNING, HttpStatus.NOT_FOUND);
    }

    public UnexpectedValueException(Class<?> clazz) {
        this(clazz, "Unexpected!");
    }

    public UnexpectedValueException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
