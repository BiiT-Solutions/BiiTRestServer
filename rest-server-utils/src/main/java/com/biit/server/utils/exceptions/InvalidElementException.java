package com.biit.server.utils.exceptions;

import java.io.Serial;

public class InvalidElementException extends Exception {
    @Serial
    private static final long serialVersionUID = -4127664690256394077L;

    public InvalidElementException(String text) {
        super(text);
    }
}
