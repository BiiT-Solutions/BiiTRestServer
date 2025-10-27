package com.biit.server.controllers.models;

/*-
 * #%L
 * Rest Server DTOs Tools
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
