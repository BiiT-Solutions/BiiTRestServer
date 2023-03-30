package com.biit.server.controller;

import com.biit.logger.ExceptionType;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.providers.CrudProvider;
import com.biit.server.exceptions.NotFoundException;
import com.biit.server.exceptions.ValidateBadRequestException;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

public abstract class BasicInsertableController<ENTITY, DTO, REPOSITORY extends JpaRepository<ENTITY, Long>,
        PROVIDER extends CrudProvider<ENTITY, Long, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends StandardController<ENTITY, DTO, REPOSITORY, PROVIDER> {

    protected CONVERTER converter;

    protected BasicInsertableController(PROVIDER provider, CONVERTER converter) {
        super(provider);
        this.converter = converter;
    }

    public DTO get(Long id) {
        final ENTITY entity = provider.get(id).orElseThrow(() -> new NotFoundException(getClass(), "Entity with id '" + id + "' not found.",
                ExceptionType.INFO));
        return converter.convert(createConverterRequest(entity));
    }

    @Override
    public List<DTO> get() {
        return provider.getAll().parallelStream().map(this::createConverterRequest).map(converter::convert).collect(Collectors.toList());
    }

    @Transactional
    public DTO update(DTO dto) {
        validate(dto);
        return converter.convert(createConverterRequest(super.provider.save(converter.
                reverse(dto))));
    }

    @Transactional
    public DTO create(DTO dto) {
        validate(dto);
        return converter.convert(createConverterRequest(super.provider.save(converter.
                reverse(dto))));
    }


    public void delete(DTO entity) {
        provider.deleteAll(converter.reverse(entity));
    }

    public void deleteAll() {
        provider.deleteAll();
    }

    protected abstract CONVERTER_REQUEST createConverterRequest(ENTITY entity);

    @Override
    public void validate(DTO dto) throws ValidateBadRequestException {

    }
}
