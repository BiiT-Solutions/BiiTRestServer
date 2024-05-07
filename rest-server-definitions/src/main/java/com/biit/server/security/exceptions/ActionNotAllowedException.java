package com.biit.server.security.exceptions;

import java.io.Serial;


public class ActionNotAllowedException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 8271412898207183464L;

    public ActionNotAllowedException(Class<?> clazz, String message) {
        super(clazz + ": " + message);
    }
}
