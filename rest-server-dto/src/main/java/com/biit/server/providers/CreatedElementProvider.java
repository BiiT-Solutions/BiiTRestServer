package com.biit.server.providers;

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


import com.biit.server.exceptions.InvalidPageSizeException;
import com.biit.server.persistence.entities.CreatedElement;
import com.biit.server.persistence.repositories.CreatedElementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public abstract class CreatedElementProvider<ENTITY extends CreatedElement, KEY, REPOSITORY extends CreatedElementRepository<ENTITY, KEY>>
        extends StorableObjectProvider<ENTITY, KEY, REPOSITORY> {

    protected CreatedElementProvider(REPOSITORY repository) {
        super(repository);
    }

    @Override
    public ENTITY save(ENTITY entity) {
        populateHash(entity);
        final ENTITY entityStored = super.save(entity);
        populateHash(entityStored);
        return entityStored;
    }

    @Override
    public List<ENTITY> saveAll(Collection<ENTITY> entities) {
        entities.forEach(this::populateHash);
        final List<ENTITY> storedEntities = super.saveAll(entities);
        storedEntities.forEach(this::populateHash);
        return storedEntities;
    }

    public Optional<ENTITY> findById(KEY id) {
        return getRepository().findById(id);
    }

    public List<ENTITY> findByIdIn(Collection<KEY> ids) {
        return getRepository().findAllById(ids);
    }


    public List<ENTITY> findByIdIn(Collection<KEY> ids, Collection<String> createdOn) {
        return getRepository().findByIdInAndCreatedOnHashIn(ids, createdOn);
    }

    public List<ENTITY> findByCreatedBy(String createdBy) {
        return getRepository().findByCreatedByHash(createdBy);
    }

    public List<ENTITY> findByCreatedBy(String createdBy, Collection<String> createdOn) {
        return getRepository().findByCreatedByHashAndCreatedOnHashIn(createdBy, createdOn);
    }

    public long countByCreatedBy(String createdBy) {
        return getRepository().countByCreatedByHash(createdBy);
    }

    public long countByCreatedBy(String createdBy, Collection<String> createdOn) {
        return getRepository().countByCreatedByHashAndCreatedOnHashIn(createdBy, createdOn);
    }

    public long count(Collection<String> createdOn) {
        return getRepository().countByCreatedOnHashIn(createdOn);
    }

    public Page<ENTITY> findByCreatedOn(String createdOn, Pageable pageable) {
        return getRepository().findByCreatedOnHash(createdOn, pageable);
    }

    public List<ENTITY> findByCreatedOn(String createdOn) {
        return getRepository().findByCreatedOnHash(createdOn);
    }

    public long countByCreatedOn(String createdOn) {
        return getRepository().countByCreatedOnHash(createdOn);
    }

    public List<ENTITY> findByUpdatedBy(String updatedBy) {
        return getRepository().findByUpdatedByHash(updatedBy);
    }

    public long countByUpdatedBy(String updatedBy) {
        return getRepository().countByUpdatedByHash(updatedBy);
    }

    public List<ENTITY> findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return getRepository().findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(lowerBound, upperBound);
    }

    public long countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return getRepository().countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(lowerBound, upperBound);
    }

    public List<ENTITY> findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return getRepository().findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(lowerBound, upperBound);
    }

    public long countByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return getRepository().countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(lowerBound, upperBound);
    }

    protected void populateHash(ENTITY entity) {
        entity.populateHash();
    }

    public List<ENTITY> findAll(int page, int size, String createdOn) {
        if (size > MAX_PAGE_SIZE) {
            throw new InvalidPageSizeException(this.getClass(), "Page size is too large. Máx allowed page size is '"
                    + MAX_PAGE_SIZE + "'.");
        }
        final Pageable pageable = PageRequest.of(page, size);
        return getRepository().findByCreatedOnHash(createdOn, pageable).getContent();
    }


    public List<ENTITY> findAll(int page, int size, Collection<String> createdOn) {
        if (size > MAX_PAGE_SIZE) {
            throw new InvalidPageSizeException(this.getClass(), "Page size is too large. Máx allowed page size is '"
                    + MAX_PAGE_SIZE + "'.");
        }
        final Pageable pageable = PageRequest.of(page, size);
        return getRepository().findByCreatedOnHashIn(createdOn, pageable).getContent();
    }


}
