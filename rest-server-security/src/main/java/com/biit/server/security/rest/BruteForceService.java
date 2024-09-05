package com.biit.server.security.rest;

import com.biit.utils.pool.BasePool;
import org.springframework.stereotype.Service;

@Service
public class BruteForceService extends BasePool<String, Integer> {
    private static final Long EXPIRATION_TIME = 10 * 60 * 1000L;
    private static final int MAX_ATTEMPTS = 10;

    public void loginSucceeded(String key) {
        removeElement(key);
    }

    public void loginFailed(String key) {
        Integer attempts = getElement(key);
        if (attempts == null) {
            attempts = 0;
        }
        attempts++;

        addElement(attempts, key);
    }

    public boolean isBlocked(String key) {
        final Integer attempts = getElement(key);
        return attempts != null && attempts >= MAX_ATTEMPTS;
    }

    @Override
    public long getExpirationTime() {
        return EXPIRATION_TIME;
    }

    @Override
    public boolean isDirty(Integer element) {
        return false;
    }

}
