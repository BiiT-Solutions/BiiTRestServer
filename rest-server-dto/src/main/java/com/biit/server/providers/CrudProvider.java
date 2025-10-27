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


import com.biit.server.logger.DtoProviderLogger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public abstract class CrudProvider<ENTITY, KEY, REPOSITORY extends JpaRepository<ENTITY, KEY>> {

    private final REPOSITORY repository;

    protected CrudProvider(REPOSITORY repository) {
        this.repository = repository;
    }

    protected REPOSITORY getRepository() {
        return repository;
    }

    public ENTITY save(ENTITY entity) {
        DtoProviderLogger.info(this.getClass(), "Saving entity: " + entity.toString());
        return repository.save(entity);
    }

    public List<ENTITY> saveAll(Collection<ENTITY> entity) {
        DtoProviderLogger.info(this.getClass(), "Saving entities: " + entity.toString());
        return repository.saveAll(entity);
    }

    public Optional<ENTITY> get(KEY id) {
        return repository.findById(id);
    }

    public List<ENTITY> getAll() {
        return repository.findAll();
    }

    public List<ENTITY> findAll() {
        return repository.findAll();
    }

    public ENTITY update(ENTITY entity) {
        DtoProviderLogger.info(this.getClass(), "Updating entities: " + entity.toString());
        return repository.save(entity);
    }

    public void delete(ENTITY entity) {
        DtoProviderLogger.info(this.getClass(), "Deleting entities: " + entity.toString());
        repository.delete(entity);
    }

    public void deleteById(KEY id) {
        DtoProviderLogger.info(this.getClass(), "Deleting entity with id: " + id);
        repository.deleteById(id);
    }

    public void deleteAll() {
        DtoProviderLogger.warning(this.getClass(), "Deleting all entities");
        repository.deleteAll();
    }

    public long count() {
        return repository.count();
    }
}
