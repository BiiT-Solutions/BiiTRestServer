package com.biit.server.persistence.entities;

import jakarta.persistence.MappedSuperclass;

import java.io.Serial;
import java.util.Objects;

@MappedSuperclass
public abstract class Element<KEY> extends CreatedElement {

    @Serial
    private static final long serialVersionUID = -3310857387118066743L;

    public abstract KEY getId();

    public abstract void setId(KEY id);

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Element<?> element = (Element<?>) o;
        return Objects.equals(getId(), element.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
