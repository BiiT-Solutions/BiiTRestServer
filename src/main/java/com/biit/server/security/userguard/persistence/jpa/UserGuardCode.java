package com.biit.server.security.userguard.persistence.jpa;

import com.biit.server.security.userguard.IGuardCode;

import javax.persistence.*;
import java.util.Date;

@Entity
public class UserGuardCode implements IGuardCode {
    public static final Long DEFAULT_EXPIRATION_TIME = 120000L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "code")
    private String code;

    @Column(name = "expiration_time")
    private long expirationTime;

    @Column(name = "creation_time")
    private long creationTime;

    @Column(name = "user_id")
    private String userId;

    public UserGuardCode() {
        this.creationTime = new Date().getTime();
    }

    public UserGuardCode(String userId, String code, long expirationTime) {
        this();
        this.code = code;
        this.userId = userId;
        this.expirationTime = new Date().getTime() + expirationTime;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public long getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(long expirationTime) {
        this.expirationTime = expirationTime;
    }

    @Override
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
