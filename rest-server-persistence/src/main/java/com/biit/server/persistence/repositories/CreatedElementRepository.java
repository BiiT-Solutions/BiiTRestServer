package com.biit.server.persistence.repositories;

import com.biit.server.persistence.entities.CreatedElement;

import java.time.LocalDateTime;
import java.util.List;

public interface CreatedElementRepository<ENTITY extends CreatedElement, KEY> extends StorableObjectRepository<ENTITY, KEY> {

    List<ENTITY> findByCreatedByHash(String createdBy);

    List<ENTITY> findByUpdatedByHash(String updatedBy);

    long countByCreatedByHash(String createdBy);

    long countByUpdatedByHash(String updatedBy);

    List<ENTITY> findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    List<ENTITY> findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    long countByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);
}
