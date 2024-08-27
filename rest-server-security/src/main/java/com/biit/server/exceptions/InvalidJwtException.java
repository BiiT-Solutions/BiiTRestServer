package com.biit.server.exceptions;


import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class InvalidJwtException extends LoggedHttpException {
    private static final long serialVersionUID = 7232994921678894330L;

    public InvalidJwtException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.INFO, HttpStatus.UNAUTHORIZED);
    }

    public InvalidJwtException(Class<?> clazz, Throwable ex) {
        super(clazz, ex);
    }

    public InvalidJwtException(Class<?> clazz, String message, Throwable ex) {
        super(clazz, message, ex);
    }

    public InvalidJwtException(Class<?> clazz, String message, ExceptionType exceptionType, HttpStatus httpStatus) {
        super(clazz, message, exceptionType, httpStatus);
    }
}
