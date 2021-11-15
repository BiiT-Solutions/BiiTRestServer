package com.biit.server.security.userguard.persistence;

import com.biit.server.security.userguard.IGuardCode;

public interface IUserGuardRepository<T extends IGuardCode> {

    T findByUserId(String userId);

    T findByCode(String code);

    T save(T userGuardCode);
}
