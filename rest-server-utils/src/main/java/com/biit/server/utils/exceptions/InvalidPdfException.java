package com.biit.server.utils.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedException;
import org.springframework.http.HttpStatus;

import java.io.Serial;

public class InvalidPdfException extends LoggedException {
    @Serial
    private static final long serialVersionUID = 7132994111673144370L;

    public InvalidPdfException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.NOT_FOUND);
    }

    public InvalidPdfException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.SEVERE, HttpStatus.NOT_FOUND);
    }

    public InvalidPdfException(Class<?> clazz) {
        this(clazz, "Zip generation failure.");
    }

    public InvalidPdfException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
