package com.biit.server.security.userguard;


import jakarta.persistence.Column;

import java.util.Date;

public class UserGuardCode {

    @Column(name = "user_code")
    private String userCode;

    @Column(name = "expiration_time")
    private long expirationTime;

    @Column(name = "creation_time")
    private long creationTime;

    @Column(name = "user_id")
    private String userId;

    public UserGuardCode() {
        this.creationTime = new Date().getTime();
    }

    public UserGuardCode(String userId, String userCode, long expirationTime) {
        this();
        this.userCode = userCode;
        this.userId = userId;
        this.expirationTime = new Date().getTime() + expirationTime;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public long getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(long expirationTime) {
        this.expirationTime = expirationTime;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(long generationTime) {
        this.creationTime = generationTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
