package com.biit.server.persistence.exceptions;


public class DatabaseOperationNotAllowed extends RuntimeException {

    public DatabaseOperationNotAllowed(Class<?> clazz, String message, Throwable cause) {
        super(clazz.getName() + ": " + message, cause);
    }
}
