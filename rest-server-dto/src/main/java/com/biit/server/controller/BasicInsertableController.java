package com.biit.server.controller;

import com.biit.logger.ExceptionType;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.ElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.exceptions.NotFoundException;
import com.biit.server.exceptions.ValidateBadRequestException;
import com.biit.server.providers.CrudProvider;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public abstract class BasicInsertableController<ENTITY, DTO extends ElementDTO, REPOSITORY extends JpaRepository<ENTITY, Long>,
        PROVIDER extends CrudProvider<ENTITY, Long, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends StandardController<ENTITY, DTO, REPOSITORY, PROVIDER> {

    private CONVERTER converter;

    protected BasicInsertableController(PROVIDER provider, CONVERTER converter) {
        super(provider);
        this.converter = converter;
    }

    public CONVERTER getConverter() {
        return converter;
    }

    public DTO get(Long id) {
        final ENTITY entity = getProvider().get(id).orElseThrow(() -> new NotFoundException(getClass(), "Entity with id '" + id + "' not found.",
                ExceptionType.INFO));
        return convert(entity);
    }

    @Override
    public List<DTO> get() {
        return convertAll(getProvider().getAll());
    }

    @Transactional
    public DTO update(DTO dto, String updaterName) {
        dto.setUpdatedBy(updaterName);
        validate(dto);
        return convert(super.getProvider().save(converter.reverse(dto)));
    }

    @Transactional
    public DTO create(DTO dto, String creatorName) {
        if (dto.getCreatedBy() == null && creatorName != null) {
            dto.setCreatedBy(creatorName);
        }
        validate(dto);
        return convert(super.getProvider().save(converter.reverse(dto)));
    }

    @Transactional
    public List<DTO> create(Collection<DTO> dtos, String creatorName) {
        dtos.forEach(dto -> {
            if (dto.getCreatedBy() == null && creatorName != null) {
                dto.setCreatedBy(creatorName);
            }
        });
        validate(dtos);
        return convertAll(super.getProvider().saveAll(reverseAll(dtos)));
    }


    public void delete(DTO entity) {
        getProvider().delete(converter.reverse(entity));
    }

    public void deleteAll() {
        getProvider().deleteAll();
    }

    protected abstract CONVERTER_REQUEST createConverterRequest(ENTITY entity);

    protected List<CONVERTER_REQUEST> createConverterRequest(Collection<ENTITY> entities) {
        final List<CONVERTER_REQUEST> requests = new ArrayList<>();
        entities.forEach(entity -> requests.add(createConverterRequest(entity)));
        return requests;
    }

    protected DTO convert(ENTITY entity) {
        return converter.convert(createConverterRequest(entity));
    }

    protected ENTITY reverse(DTO dto) {
        return converter.reverse(dto);
    }

    protected List<DTO> convertAll(Collection<ENTITY> entities) {
        return converter.convertAll(entities.stream().map(this::createConverterRequest).collect(Collectors.toList()));
    }

    protected List<ENTITY> reverseAll(Collection<DTO> dtos) {
        return converter.reverseAll(dtos);
    }

    @Override
    public void validate(DTO dto) throws ValidateBadRequestException {

    }

    @Override
    public void validate(Collection<DTO> dtos) throws ValidateBadRequestException {
        dtos.forEach(this::validate);
    }
}
