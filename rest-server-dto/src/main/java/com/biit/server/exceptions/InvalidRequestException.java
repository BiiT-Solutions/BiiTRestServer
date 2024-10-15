package com.biit.server.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidRequestException extends LoggedException {

    @Serial
    private static final long serialVersionUID = 5254899847979373672L;

    public InvalidRequestException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.BAD_REQUEST);
    }

    public InvalidRequestException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.SEVERE, HttpStatus.BAD_REQUEST);
    }

    public InvalidRequestException(Class<?> clazz) {
        this(clazz, "Invalid request");
    }

    public InvalidRequestException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
