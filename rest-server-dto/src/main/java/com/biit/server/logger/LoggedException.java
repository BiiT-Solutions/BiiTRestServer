package com.biit.server.logger;

import com.biit.logger.ExceptionType;
import org.springframework.http.HttpStatus;

public abstract class LoggedException extends RuntimeException {
    private static final long serialVersionUID = -2118048384077287599L;
    private final HttpStatus status;

    public LoggedException(Class<?> clazz, String message, ExceptionType type) {
        this(clazz, message, type, null);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e, ExceptionType type, HttpStatus status) {
        this(clazz, message, type, status);
        ExceptionLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, ExceptionType type, HttpStatus status) {
        super(message);
        this.status = status;
        final String className = clazz.getName();
        switch (type) {
            case INFO:
                ExceptionLogger.info(className, message);
                break;
            case WARNING:
                ExceptionLogger.warning(className, message);
                break;
            case SEVERE:
                ExceptionLogger.severe(className, message);
                break;
            default:
                ExceptionLogger.debug(className, message);
                break;
        }
    }

    public LoggedException(Class<?> clazz, Throwable e, HttpStatus status) {
        this(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e, HttpStatus status) {
        super(message, e);
        this.status = status;
        ExceptionLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, Throwable e) {
        super(e);
        this.status = null;
        ExceptionLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e) {
        super(message, e);
        this.status = null;
        ExceptionLogger.errorMessage(clazz, e);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
