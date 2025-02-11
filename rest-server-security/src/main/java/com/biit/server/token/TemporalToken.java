package com.biit.server.token;


import com.biit.server.security.IAuthenticatedUser;

import java.time.LocalDateTime;

public class TemporalToken {

    private Long id;

    private String userUUID;

    private String content;

    private LocalDateTime expirationTime;

    public TemporalToken() {
        super();
    }

    public TemporalToken(IAuthenticatedUser user, LocalDateTime expirationTime) {
        setUserUUID(user.getUID());
        setExpirationTime(expirationTime);
    }

    public TemporalToken(String content) {
        super();
        setContent(content);
    }

    public String getUserUUID() {
        return userUUID;
    }

    public void setUserUUID(String userUUID) {
        this.userUUID = userUUID;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(LocalDateTime expirationTime) {
        this.expirationTime = expirationTime;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof TemporalToken that)) {
            return false;
        }
        return content.equals(that.content);
    }

    @Override
    public int hashCode() {
        return content.hashCode();
    }
}
