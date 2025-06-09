package com.biit.server.exceptions;

import com.biit.logger.ExceptionType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidPageSizeException extends InvalidRequestException {

    @Serial
    private static final long serialVersionUID = -1216757588175661560L;

    public InvalidPageSizeException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type);
    }

    public InvalidPageSizeException(Class<?> clazz, String message) {
        super(clazz, message);
    }

    public InvalidPageSizeException(Class<?> clazz) {
        super(clazz);
    }

    public InvalidPageSizeException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
