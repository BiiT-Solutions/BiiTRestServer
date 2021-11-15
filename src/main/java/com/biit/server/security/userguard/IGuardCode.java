package com.biit.server.security.userguard;

public interface IGuardCode {

    String getCode();

    long getExpirationTime();

    long getCreationTime();

    String getUserId();
}
