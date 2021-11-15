package com.biit.server.security.userguard;

import com.biit.server.logger.RestServerLogger;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.utils.pool.BasePool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserGuardPool extends BasePool<UserGuardCode, IAuthenticatedUser> {
    private final long expirationTime;

    @Autowired
    public UserGuardPool(@Value("${userguard.expiration}") String expirationTime) {
        long definedExpirationTime;
        if (expirationTime == null) {
            definedExpirationTime = UserGuardCode.DEFAULT_EXPIRATION_TIME;
        } else {
            try {
                definedExpirationTime = Long.parseLong(expirationTime);
            } catch (NumberFormatException e) {
                RestServerLogger.warning(this.getClass().getName(), "Property 'userguard.expiration' value '{}' is invalid", expirationTime);
                definedExpirationTime = UserGuardCode.DEFAULT_EXPIRATION_TIME;
            }
        }
        this.expirationTime = definedExpirationTime;
    }

    @Override
    public boolean isDirty(IAuthenticatedUser element) {
        return false;
    }

    @Override
    public long getExpirationTime() {
        return expirationTime;
    }

    public boolean existsGuardCode(UserGuardCode guardCode) {
        return getElementsById().containsKey(guardCode);
    }

    public UserGuardCode getUserGuardCode(String guardCode) {
        return getElementsById().keySet().stream().filter(userGuardCode -> Objects.equals(userGuardCode.getCode(), guardCode)).findAny().orElse(null);
    }
}
