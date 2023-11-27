package com.biit.server.exceptions;

public enum CustomErrorCodes {

    CONSTRAINT_VIOLATION("00001");

    private final String code;

    CustomErrorCodes(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
