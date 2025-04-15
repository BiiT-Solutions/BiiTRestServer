package com.biit.server.security.exceptions;

import java.io.Serial;

public class InvalidUserException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = -6174348123555253409L;

    public InvalidUserException(Class<?> clazz, String message) {
        super(clazz + ": " + message);
    }
}
