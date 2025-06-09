package com.biit.server.providers;

import com.biit.server.persistence.entities.StorableObject;
import com.biit.server.persistence.repositories.StorableObjectRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class StorableObjectProvider<ENTITY extends StorableObject, KEY, REPOSITORY extends StorableObjectRepository<ENTITY, KEY>> {

    private final REPOSITORY repository;

    public StorableObjectProvider(REPOSITORY repository) {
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

    public List<ENTITY> findAll(int page, int size) {
        final Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable).getContent();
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

    public void deleteAll(Collection<ENTITY> entities) {
        repository.deleteAll(entities);
    }

    public long count() {
        return repository.count();
    }
}
