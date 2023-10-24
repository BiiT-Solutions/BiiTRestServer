package com.biit.server.providers;


import com.biit.server.persistence.entities.CreatedElement;
import com.biit.server.persistence.repositories.CreatedElementRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public abstract class CreatedElementProvider<ENTITY extends CreatedElement, KEY, REPOSITORY extends CreatedElementRepository<ENTITY, KEY>> {

    private final REPOSITORY repository;

    public CreatedElementProvider(REPOSITORY repository) {
        this.repository = repository;
    }

    protected REPOSITORY getRepository() {
        return repository;
    }

    public ENTITY save(ENTITY entity) {
        return repository.save(entity);
    }

    public List<ENTITY> saveAll(Collection<ENTITY> entity) {
        return repository.saveAll(entity);
    }

    public Optional<ENTITY> get(KEY id) {
        return repository.findById(id);
    }

    public List<ENTITY> findByCreatedBy() {
        return repository.findAll();
    }

    public List<ENTITY> findByCreatedBy(String createdBy) {
        return repository.findByCreatedBy(createdBy);
    }

    public long countByCreatedBy(String createdBy) {
        return repository.countByCreatedBy(createdBy);
    }

    public List<ENTITY> findByUpdatedBy(String updatedBy) {
        return repository.findByUpdatedBy(updatedBy);
    }

    public List<ENTITY> getAll() {
        return repository.findAll();
    }

    public List<ENTITY> findAll() {
        return repository.findAll();
    }

    public long countByUpdatedBy(String updatedBy) {
        return repository.countByUpdatedBy(updatedBy);
    }

    public ENTITY update(ENTITY entity) {
        return repository.save(entity);
    }

    public void delete(ENTITY entity) {
        repository.delete(entity);
    }

    public void deleteById(KEY id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public long count() {
        return repository.count();
    }
}
