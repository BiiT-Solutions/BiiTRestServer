package com.biit.server.persistence.repositories;

import com.biit.server.persistence.entities.CreatedElement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CreatedElementRepository<ENTITY extends CreatedElement, KEY> extends JpaRepository<ENTITY, KEY> {

    List<ENTITY> findByCreatedBy(String createdBy);

    List<ENTITY> findByUpdatedBy(String updatedBy);

    long countByCreatedBy(String createdBy);

    long countByUpdatedBy(String updatedBy);

    List<ENTITY> findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    List<ENTITY> findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);

    long countByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound);
}
