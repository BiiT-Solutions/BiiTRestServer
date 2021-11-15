package com.biit.server.security.userguard.persistence.memory;

import com.biit.server.security.userguard.persistence.IUserGuardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OnMemoryRepository implements IUserGuardRepository<GuardCode> {

    private final UserGuardPool userGuardPool;

    @Autowired
    public OnMemoryRepository(UserGuardPool userGuardPool) {
        this.userGuardPool = userGuardPool;
    }

    @Override
    public GuardCode findByUserId(String userId) {
        return userGuardPool.getKey(userId);
    }

    @Override
    public GuardCode findByCode(String code) {
        return userGuardPool.getUserGuardCode(code);
    }

    @Override
    public GuardCode save(GuardCode userGuardCode) {
        userGuardPool.addElement(userGuardCode.getUserId(), userGuardCode);
        return userGuardCode;
    }


}
