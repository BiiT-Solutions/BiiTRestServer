package com.biit.server.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class UserBlockedException extends LoggedHttpException {
    private static final long serialVersionUID = 7032994921678894370L;

    public UserBlockedException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.INFO, HttpStatus.UNAUTHORIZED);
    }
}
