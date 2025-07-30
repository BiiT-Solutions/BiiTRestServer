package com.biit.server.persistence.repositories;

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
