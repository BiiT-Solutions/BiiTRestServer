package com.biit.server.controller;

import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.ElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.persistence.entities.Element;
import com.biit.server.persistence.repositories.ElementRepository;
import com.biit.server.providers.ElementProvider;

/**
 * Controller with all CRUD operations by default on an Element implementation.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <REPOSITORY>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 */
public abstract class BasicElementController<ENTITY extends Element<KEY>, KEY, DTO extends ElementDTO<KEY>, REPOSITORY extends ElementRepository<ENTITY, KEY>,
        PROVIDER extends ElementProvider<ENTITY, KEY, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends CreatedElementController<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER> {

    protected BasicElementController(PROVIDER provider, CONVERTER converter) {
        super(provider, converter);
    }

}
