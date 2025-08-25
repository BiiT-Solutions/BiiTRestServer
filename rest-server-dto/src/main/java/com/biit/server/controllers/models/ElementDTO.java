package com.biit.server.controllers.models;

import java.util.Objects;

public abstract class ElementDTO<KEY> extends CreatedElementDTO {

    public static final int MAX_BIG_FIELD_LENGTH = 255;
    public static final int MAX_NORMAL_FIELD_LENGTH = 50;
    public static final int MAX_SMALL_FIELD_LENGTH = 25;
    public static final int MAX_TINY_FIELD_LENGTH = 10;
    public static final int MIN_FIELD_LENGTH = 2;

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
