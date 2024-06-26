package com.biit.server.rest.models;

import com.biit.server.persistence.repositories.ElementRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MyEntityRepository extends ElementRepository<MyEntity, Long> {
}
