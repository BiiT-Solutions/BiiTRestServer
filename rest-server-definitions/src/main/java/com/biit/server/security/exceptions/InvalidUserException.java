package com.biit.server.security.exceptions;

public class InvalidUserException extends RuntimeException {

    public InvalidUserException(Class<?> clazz, String message) {
        super(clazz + ": " + message);
    }
}
