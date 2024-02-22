package com.biit.server.utils.exceptions;

import java.io.Serial;

public class EmptyPdfBodyException extends Exception {
    @Serial
    private static final long serialVersionUID = -8217546492378482320L;

    public EmptyPdfBodyException(String text) {
        super(text);
    }
}
