package com.biit.server.converters.models;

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
