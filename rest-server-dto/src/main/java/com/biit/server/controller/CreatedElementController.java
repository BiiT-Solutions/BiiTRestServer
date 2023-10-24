package com.biit.server.controller;

import com.biit.logger.ExceptionType;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.exceptions.NotFoundException;
import com.biit.server.logger.DtoControllerLogger;
import com.biit.server.persistence.entities.CreatedElement;
import com.biit.server.persistence.repositories.CreatedElementRepository;
import com.biit.server.providers.CreatedElementProvider;

import java.util.List;

public abstract class CreatedElementController<ENTITY extends CreatedElement, KEY, DTO extends CreatedElementDTO, REPOSITORY
        extends CreatedElementRepository<ENTITY, KEY>,
        PROVIDER extends CreatedElementProvider<ENTITY, KEY, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends SimpleController<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER> {

    protected CreatedElementController(PROVIDER provider, CONVERTER converter) {
        super(provider, converter);
    }


    public void delete(DTO entity, String deletedBy) {
        DtoControllerLogger.info(this.getClass(), "Entity '{}' deleted by '{}'.", entity, deletedBy);
        getProvider().delete(getConverter().reverse(entity));
    }

    public void deleteAll() {
        getProvider().deleteAll();
    }

    public long count() {
        return getProvider().count();
    }

    public DTO get(KEY id) {
        final ENTITY entity = getProvider().get(id).orElseThrow(() -> new NotFoundException(getClass(), "Entity with id '" + id + "' not found.",
                ExceptionType.INFO));
        return convert(entity);
    }

    public List<DTO> get() {
        return convertAll(getProvider().findByCreatedBy());
    }

    public List<DTO> getByCreatedBy(String createdBy) {
        return convertAll(getProvider().findByCreatedBy(createdBy));
    }

    public long countByCreatedBy(String createdBy) {
        return getProvider().countByCreatedBy(createdBy);
    }

    public List<DTO> getByUpdatedBy(String updatedBy) {
        return convertAll(getProvider().findByUpdatedBy(updatedBy));
    }

    public long countByUpdatedBy(String updatedBy) {
        return getProvider().countByUpdatedBy(updatedBy);
    }

    public void deleteById(KEY id) {
        getProvider().deleteById(id);
    }
}
