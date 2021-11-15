package com.biit.server.security.userguard.persistence.configuration;

import com.biit.server.security.userguard.persistence.jpa.OnDatabaseRepository;
import com.biit.server.security.userguard.persistence.IUserGuardRepository;
import com.biit.server.security.userguard.persistence.memory.OnMemoryRepository;
import com.biit.server.security.userguard.persistence.memory.UserGuardPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

/**
 * Selects to persist UserGuard on memory or database for single servers or load balanced servers.
 */
@Configuration
public class UserGuardPersistenceConfiguration {


    @Autowired
    private UserGuardPool userGuardPool;

    @Autowired
    private OnDatabaseRepository onDatabaseRepository;

    @Bean
    @Conditional(OnDatabaseCondition.class)
    public IUserGuardRepository getDatabaseService() {
        return onDatabaseRepository;
    }

    @Bean
    @Conditional(OnMemoryCondition.class)
    public IUserGuardRepository getMemoryService() {
        return new OnMemoryRepository(userGuardPool);
    }

}
