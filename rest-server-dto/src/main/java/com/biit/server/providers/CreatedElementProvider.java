package com.biit.server.providers;


import com.biit.server.persistence.entities.CreatedElement;
import com.biit.server.persistence.repositories.CreatedElementRepository;

import java.util.List;

public abstract class CreatedElementProvider<ENTITY extends CreatedElement, KEY, REPOSITORY extends CreatedElementRepository<ENTITY, KEY>>
        extends StorableObjectProvider<ENTITY, KEY, REPOSITORY> {

    public CreatedElementProvider(REPOSITORY repository) {
        super(repository);
    }

    public List<ENTITY> findByCreatedBy() {
        return getRepository().findAll();
    }

    public List<ENTITY> findByCreatedBy(String createdBy) {
        return getRepository().findByCreatedBy(createdBy);
    }

    public long countByCreatedBy(String createdBy) {
        return getRepository().countByCreatedBy(createdBy);
    }

    public List<ENTITY> findByUpdatedBy(String updatedBy) {
        return getRepository().findByUpdatedBy(updatedBy);
    }

    public long countByUpdatedBy(String updatedBy) {
        return getRepository().countByUpdatedBy(updatedBy);
    }
}
