package com.biit.server.persistence.repositories;

/*-
 * #%L
 * Rest Server Persistence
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

import com.biit.server.persistence.entities.CreatedElement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CreatedElementRepository<ENTITY extends CreatedElement, KEY> extends StorableObjectRepository<ENTITY, KEY> {

    List<ENTITY> findByCreatedByHash(String createdBy);

    List<ENTITY> findByUpdatedByHash(String updatedBy);

    List<ENTITY> findByCreatedOnHash(String createdOn);

    Page<ENTITY> findByCreatedOnHash(String createdOn, Pageable pageable);

    Page<ENTITY> findByCreatedOnHashIn(Collection<String> createdOn, Pageable pageable);

    List<ENTITY> findByCreatedByHashAndCreatedOnHashIn(String createdBy, Collection<String> createdOn);

    List<ENTITY> findByIdInAndCreatedOnHashIn(Collection<KEY> ids, Collection<String> createdOn);

    long countByCreatedByHash(String createdBy);

    long countByCreatedByHashAndCreatedOnHashIn(String createdBy, Collection<String> createdOn);

    long countByCreatedOnHashIn(Collection<String> createdOn);

    long countByUpdatedByHash(String updatedBy);

    long countByCreatedOnHash(String createdOn);

    List<ENTITY> findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    List<ENTITY> findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    long countByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);
}
