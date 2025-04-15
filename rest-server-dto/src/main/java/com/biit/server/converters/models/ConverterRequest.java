package com.biit.server.converters.models;

import com.biit.logger.ExceptionType;
import com.biit.server.exceptions.InvalidRequestException;

import java.util.Optional;

public class ConverterRequest<T> {
    public ConverterRequest(T entity) {
        this.entity = entity;
    }

    public ConverterRequest(Optional<T> entity) {
        entity.ifPresent(ent -> this.entity = ent);
    }

    private T entity;

    public boolean hasEntity() {
        return entity != null;
    }

    public T getEntity() {
        if (entity == null) {
            throw new InvalidRequestException(this.getClass(), "Entity could not be converted into a proper object.\n ", ExceptionType.WARNING);
        }
        return entity;
    }

    public void setEntity(T entity) {
        this.entity = entity;
    }
}
