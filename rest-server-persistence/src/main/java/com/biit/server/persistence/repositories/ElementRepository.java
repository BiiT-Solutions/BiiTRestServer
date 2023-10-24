package com.biit.server.persistence.repositories;

import com.biit.server.persistence.entities.Element;

public interface ElementRepository<ENTITY extends Element<KEY>, KEY> extends CreatedElementRepository<ENTITY, KEY> {
}
