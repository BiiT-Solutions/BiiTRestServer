package com.biit.server.logger;

import com.biit.logger.ExceptionType;
import org.springframework.http.HttpStatus;

public abstract class LoggedException extends RuntimeException {
    private static final long serialVersionUID = -2118048384077287599L;
    private HttpStatus status;

    public LoggedException(Class<?> clazz, String message, ExceptionType type) {
        this(clazz, message, type, null);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e, ExceptionType type, HttpStatus status) {
        this(clazz, message, type, status);
        DtoControllerLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, ExceptionType type, HttpStatus status) {
        super(message);
        this.status = status;
        final String className = clazz.getName();
        switch (type) {
            case INFO:
                DtoControllerLogger.info(className, message);
                break;
            case WARNING:
                DtoControllerLogger.warning(className, message);
                break;
            case SEVERE:
                DtoControllerLogger.severe(className, message);
                break;
            default:
                DtoControllerLogger.debug(className, message);
                break;
        }
    }

    public LoggedException(Class<?> clazz, Throwable e, HttpStatus status) {
        this(clazz, e);
        this.status = status;
    }

    public LoggedException(Class<?> clazz, String message, Throwable e, HttpStatus status) {
        super(message, e);
        this.status = status;
        DtoControllerLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, Throwable e) {
        super(e);
        DtoControllerLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e) {
        super(message, e);
        DtoControllerLogger.errorMessage(clazz, e);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
