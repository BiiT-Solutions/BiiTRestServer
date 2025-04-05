package com.biit.server.providers;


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
