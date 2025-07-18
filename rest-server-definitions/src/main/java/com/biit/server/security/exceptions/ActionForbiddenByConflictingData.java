package com.biit.server.security.exceptions;


import java.io.Serial;

public class ActionForbiddenByConflictingData extends RuntimeException {


    @Serial
    private static final long serialVersionUID = -3721266685002576741L;

    public ActionForbiddenByConflictingData(Class<?> clazz, String message) {
        super(clazz + ": " + message);
    }
}
