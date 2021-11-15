package com.biit.server.security.userguard.persistence.memory;


import com.biit.server.security.userguard.IGuardCode;

import java.util.Date;

public class GuardCode implements IGuardCode {
    public static final Long DEFAULT_EXPIRATION_TIME = 120000L;

    private final String code;
    private final long expirationTime;
    private final long creationTime;
    private final String userId;

    public GuardCode(String userId, String code, long expirationTime) {
        this.userId = userId;
        this.code = code;
        this.expirationTime = new Date().getTime() + expirationTime;
        this.creationTime = new Date().getTime();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((code == null) ? 0 : code.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final GuardCode other = (GuardCode) obj;
        if (code == null) {
            if (other.code != null) {
                return false;
            }
        } else if (!code.equals(other.code)) {
            return false;
        }
        return true;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public long getExpirationTime() {
        return expirationTime;
    }

    @Override
    public long getCreationTime() {
        return creationTime;
    }

    @Override
    public String toString() {
        return code;
    }

    @Override
    public String getUserId() {
        return userId;
    }
}
