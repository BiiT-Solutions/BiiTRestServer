package com.biit.server.exceptions;

import org.modelmapper.spi.ErrorMessage;

import java.io.Serial;
import java.io.Serializable;

public class ErrorResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = -3296687318782961235L;
    private final Throwable cause;
    private final String message;
    private final String code;

    public ErrorResponse(String message) {
        this(message, null);
    }

    public ErrorResponse(String message, Throwable cause) {
        this(message, null, cause);
    }

    public ErrorResponse(String message, String code, Throwable cause) {
        this.message = message;
        this.cause = cause;
        this.code = code;
    }

    public Throwable getCause() {
        return cause;
    }

    public String getMessage() {
        return message;
    }

    public String getCode() {
        if (code != null) {
            return code;
        }
        if (message != null) {
            return message.replaceAll(" ", "_").toLowerCase();
        }
        return null;
    }

    @Override
    public int hashCode() {
        return this.message.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ErrorMessage e)) {
            return false;
        } else {
            return this.message.equals(e.getMessage()) && this.cause.equals(e.getCause());
        }
    }

    @Override
    public String toString() {
        return this.message;
    }
}
