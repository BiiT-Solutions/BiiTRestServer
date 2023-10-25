package com.biit.server.persistence.repositories;

import com.biit.server.persistence.entities.StorableObject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorableObjectRepository<ENTITY extends StorableObject, KEY> extends JpaRepository<ENTITY, KEY> {
}
