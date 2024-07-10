package com.biit.server.email;

import com.biit.utils.pool.BasePool;
import org.springframework.stereotype.Component;

@Component
public class EmailSendPool extends BasePool<String, String> {
    private static final Long WARNING_POOL_TIME = (long) (15 * 24 * 60 * 60 * 1000);

    @Override
    public long getExpirationTime() {
        return WARNING_POOL_TIME;
    }

    @Override
    public boolean isDirty(String element) {
        return false;
    }
}
