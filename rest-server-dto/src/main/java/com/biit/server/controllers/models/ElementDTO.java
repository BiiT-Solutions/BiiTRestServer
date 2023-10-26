package com.biit.server.controllers.models;

import java.util.Objects;

public abstract class ElementDTO<KEY> extends CreatedElementDTO {

    public abstract KEY getId();

    public abstract void setId(KEY id);

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ElementDTO<?> that)) {
            return false;
        }
        return Objects.equals(getId(), that.getId()) && Objects.equals(getCreatedAt(), that.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getCreatedAt());
    }
}
