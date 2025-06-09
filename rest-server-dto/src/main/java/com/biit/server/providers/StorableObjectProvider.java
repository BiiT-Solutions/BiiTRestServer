package com.biit.server.providers;

import com.biit.server.exceptions.InvalidPageSizeException;
import com.biit.server.persistence.entities.StorableObject;
import com.biit.server.persistence.repositories.StorableObjectRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class StorableObjectProvider<ENTITY extends StorableObject, KEY, REPOSITORY extends StorableObjectRepository<ENTITY, KEY>> {

    public static final int DEFAULT_PAGE_SIZE = 1000;
    public static final int MAX_PAGE_SIZE = 10000;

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

    public List<ENTITY> findAll() {
        return findAll(0, DEFAULT_PAGE_SIZE);
    }

    public List<ENTITY> findAll(int page, int size) {
        if (size > MAX_PAGE_SIZE) {
            throw new InvalidPageSizeException(this.getClass(), "Page size is too large. Máx allowed page size is '"
                    + MAX_PAGE_SIZE + "'.");
        }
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
