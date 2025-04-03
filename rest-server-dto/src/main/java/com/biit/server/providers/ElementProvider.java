package com.biit.server.providers;


import com.biit.server.persistence.entities.Element;
import com.biit.server.persistence.repositories.ElementRepository;

public abstract class ElementProvider<ENTITY extends Element<KEY>, KEY, REPOSITORY extends ElementRepository<ENTITY, KEY>>
        extends CreatedElementProvider<ENTITY, KEY, REPOSITORY> {

    protected ElementProvider(REPOSITORY repository) {
        super(repository);
    }
}
