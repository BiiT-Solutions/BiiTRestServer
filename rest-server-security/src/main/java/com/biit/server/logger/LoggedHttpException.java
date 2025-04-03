package com.biit.server.logger;

import com.biit.logger.ExceptionType;
import org.springframework.http.HttpStatus;

import java.io.Serial;

public abstract class LoggedHttpException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -2118048384077287599L;
    private final HttpStatus status;

    protected LoggedHttpException(Class<?> clazz, String message, ExceptionType type, HttpStatus status) {
        super(message);
        this.status = status;
        final String className = clazz.getName();
        switch (type) {
            case INFO:
                RestServerLogger.info(className, message);
                break;
            case WARNING:
                RestServerLogger.warning(className, message);
                break;
            case SEVERE:
                RestServerLogger.severe(className, message);
                break;
            default:
                RestServerLogger.debug(className, message);
                break;
        }
    }

    protected LoggedHttpException(Class<?> clazz, Throwable e, HttpStatus status) {
        super(e);
        RestServerLogger.errorMessage(clazz, e);
        this.status = status;
    }

    protected LoggedHttpException(Class<?> clazz, String message, Throwable e, HttpStatus status) {
        super(e);
        RestServerLogger.errorMessage(clazz, e);
        this.status = status;
    }

    public LoggedHttpException(Class<?> clazz, Throwable e) {
        super(e);
        RestServerLogger.errorMessage(clazz, e);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    protected LoggedHttpException(Class<?> clazz, String message, Throwable e) {
        super(message, e);
        RestServerLogger.errorMessage(clazz, e);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
