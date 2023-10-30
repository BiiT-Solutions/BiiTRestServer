package com.biit.server.rest;

import com.biit.server.controller.ElementController;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.ElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.persistence.entities.Element;
import com.biit.server.persistence.repositories.ElementRepository;
import com.biit.server.providers.ElementProvider;

/**
 * Basic REST endpoints that includes the classical CRUD operations using a JpaRepository.
 *
 * @param <ENTITY>
 * @param <KEY>
 * @param <DTO>
 * @param <REPOSITORY>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 * @param <CONTROLLER>
 */
public abstract class ElementServices<
        ENTITY extends Element<KEY>, KEY, DTO extends ElementDTO<KEY>,
        REPOSITORY extends ElementRepository<ENTITY, KEY>,
        PROVIDER extends ElementProvider<ENTITY, KEY, REPOSITORY>,
        CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>,
        CONTROLLER extends ElementController<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER>>
        extends CreatedElementServices<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER, CONTROLLER> {

    protected ElementServices(CONTROLLER controller) {
        super(controller);
    }

}
