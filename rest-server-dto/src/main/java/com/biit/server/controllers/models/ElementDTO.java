package com.biit.server.controllers.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class ElementDTO<KEY> extends CreatedElementDTO {
    private KEY id;

    private LocalDateTime updatedAt;

    private String updatedBy;

    public KEY getId() {
        return id;
    }

    public void setId(KEY id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ElementDTO)) {
            return false;
        }
        final ElementDTO that = (ElementDTO) o;
        return Objects.equals(getId(), that.getId()) && Objects.equals(getCreatedAt(), that.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getCreatedAt());
    }
}
