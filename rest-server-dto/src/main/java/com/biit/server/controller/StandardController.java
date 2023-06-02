package com.biit.server.controller;

import com.biit.server.controllers.models.Validates;
import com.biit.server.providers.CrudProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public abstract class StandardController<ENTITY, DTO, REPOSITORY extends JpaRepository<ENTITY, Long>,
        PROVIDER extends CrudProvider<ENTITY, Long, REPOSITORY>> implements Validates<DTO> {
    private final PROVIDER provider;

    protected StandardController(PROVIDER provider) {
        this.provider = provider;
    }

    public PROVIDER getProvider() {
        return provider;
    }

    public abstract Collection<DTO> get();

    public abstract DTO get(Long id);

    public void deleteById(Long id) {
        getProvider().deleteById(id);
    }

    public void deleteAll() {
        getProvider().deleteAll();
    }

    public long count() {
        return getProvider().count();
    }
}
