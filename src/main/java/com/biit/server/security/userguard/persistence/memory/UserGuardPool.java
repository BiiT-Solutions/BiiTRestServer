package com.biit.server.security.userguard.persistence.memory;

import com.biit.server.logger.RestServerLogger;
import com.biit.utils.pool.BasePool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserGuardPool extends BasePool<GuardCode, String> {
    public static final long DEFAULT_USERGUARD_EXPIRATION_TIME = 300000;
    private final long expirationTime;

    @Autowired
    public UserGuardPool(@Value("${userguard.expiration:" + DEFAULT_USERGUARD_EXPIRATION_TIME + "}") String expirationTime) {
        long definedExpirationTime;
        if (expirationTime == null) {
            definedExpirationTime = GuardCode.DEFAULT_EXPIRATION_TIME;
        } else {
            try {
                definedExpirationTime = Long.parseLong(expirationTime);
            } catch (NumberFormatException e) {
                RestServerLogger.warning(this.getClass().getName(), "Property 'userguard.expiration' value '{}' is invalid", expirationTime);
                definedExpirationTime = GuardCode.DEFAULT_EXPIRATION_TIME;
            }
        }
        this.expirationTime = definedExpirationTime;
    }

    @Override
    public boolean isDirty(String userId) {
        return false;
    }

    @Override
    public long getExpirationTime() {
        return expirationTime;
    }

    public boolean existsGuardCode(GuardCode guardCode) {
        return getElementsById().containsKey(guardCode);
    }

    public GuardCode getUserGuardCode(String guardCode) {
        return getElementsById().keySet().stream().filter(userGuardCode -> Objects.equals(userGuardCode.getCode(), guardCode)).findAny().orElse(null);
    }
}
