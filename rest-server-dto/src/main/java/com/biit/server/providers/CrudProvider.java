package com.biit.server.providers;



import com.biit.server.persistence.entities.Element;
import com.biit.server.persistence.repositories.ElementRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public abstract class CrudProvider<ENTITY extends Element, KEY, REPOSITORY extends ElementRepository<ENTITY, KEY>> {

    private final REPOSITORY repository;

    public CrudProvider(REPOSITORY repository) {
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

    public List<ENTITY> getAll() {
        return repository.findAll();
    }

    public List<ENTITY> getAll(String username) {
        return repository.findByCreatedBy(username);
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
