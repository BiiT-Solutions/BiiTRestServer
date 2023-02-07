package com.biit.server.client.exceptions;

public class NoJwtFoundException extends RuntimeException {

    private static final long serialVersionUID = 36828536038371416L;

    public NoJwtFoundException(String message) {
        super(message);
    }

    public NoJwtFoundException(String message, Throwable e) {
        super(message, e);
    }
}
