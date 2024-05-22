package com.biit.server.controller;

import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.controllers.models.Validates;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.exceptions.ValidateBadRequestException;
import com.biit.server.persistence.entities.CreatedElement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


/**
 * SimpleController includes all operations that not requires a repository to be performed.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 */
public abstract class SimpleController<ENTITY extends CreatedElement, DTO extends CreatedElementDTO, PROVIDER, CONVERTER_REQUEST
        extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>> implements Validates<DTO> {
    private final PROVIDER provider;
    private final CONVERTER converter;

    protected SimpleController(PROVIDER provider, CONVERTER converter) {
        this.provider = provider;
        this.converter = converter;
    }

    public PROVIDER getProvider() {
        return provider;
    }

    public CONVERTER getConverter() {
        return converter;
    }

    protected abstract CONVERTER_REQUEST createConverterRequest(ENTITY entity);

    protected List<CONVERTER_REQUEST> createConverterRequest(Collection<ENTITY> entities) {
        final List<CONVERTER_REQUEST> requests = new ArrayList<>();
        entities.forEach(entity -> requests.add(createConverterRequest(entity)));
        return requests;
    }

    protected DTO convert(ENTITY entity) {
        return getConverter().convert(createConverterRequest(entity));
    }

    protected ENTITY reverse(DTO dto) {
        return getConverter().reverse(dto);
    }

    protected List<DTO> convertAll(Collection<ENTITY> entities) {
        return getConverter().convertAll(entities.stream().map(this::createConverterRequest).collect(Collectors.toList()));
    }

    protected List<ENTITY> reverseAll(Collection<DTO> dtos) {
        return getConverter().reverseAll(dtos);
    }

    public abstract DTO create(DTO dto, String creatorName);

    public abstract Collection<DTO> create(Collection<DTO> dtos, String creatorName);


    @Override
    public void validate(DTO dto) throws ValidateBadRequestException {

    }

    @Override
    public void validate(Collection<DTO> dtos) throws ValidateBadRequestException {
        dtos.forEach(this::validate);
    }

}
