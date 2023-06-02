package com.biit.server.security.userguard;


import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Entity
@Cacheable
@Table(name = "user_guard_code")
public class UserGuardCode {
    public static final long DEFAULT_EXPIRATION_TIME = 120000L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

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

    public Integer getId() {
        return id;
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
