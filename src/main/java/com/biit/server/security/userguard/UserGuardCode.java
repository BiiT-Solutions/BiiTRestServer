package com.biit.server.security.userguard;


import java.util.Date;

public class UserGuardCode {
    public static final Long DEFAULT_EXPIRATION_TIME = 120000L;

    private String code;
    private long expirationTime;
    private long generationTime;

    public UserGuardCode(String code, long expirationTime) {
        this.code = code;
        this.expirationTime = new Date().getTime() + expirationTime;
        this.generationTime = new Date().getTime();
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
        final UserGuardCode other = (UserGuardCode) obj;
        if (code == null) {
            if (other.code != null) {
                return false;
            }
        } else if (!code.equals(other.code)) {
            return false;
        }
        return true;
    }

    public String getCode() {
        return code;
    }

    public long getExpirationTime() {
        return expirationTime;
    }

    public long getGenerationTime() {
        return generationTime;
    }

    @Override
    public String toString() {
        return code;
    }

}
