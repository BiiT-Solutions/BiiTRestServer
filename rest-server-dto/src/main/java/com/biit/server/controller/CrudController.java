package com.biit.server.controller;

import com.biit.logger.ExceptionType;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.exceptions.NotFoundException;
import com.biit.server.logger.DtoControllerLogger;
import com.biit.server.providers.CrudProvider;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Controller with all CRUD operations by default.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <REPOSITORY>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 */
public abstract class CrudController<ENTITY, DTO extends CreatedElementDTO, REPOSITORY extends JpaRepository<ENTITY, Long>,
        PROVIDER extends CrudProvider<ENTITY, Long, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends SimpleController<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER> {

    protected CrudController(PROVIDER provider, CONVERTER converter) {
        super(provider, converter);
    }


    @Transactional
    public DTO update(DTO dto, String updaterName) {
        validate(dto);
        return convert(super.getProvider().save(getConverter().reverse(dto)));
    }

    @Transactional
    public DTO create(DTO dto, String creatorName) {
        validate(dto);
        return convert(super.getProvider().save(getConverter().reverse(dto)));
    }

    @Transactional
    public List<DTO> create(Collection<DTO> dtos, String creatorName) {
        validate(dtos);
        return convertAll(super.getProvider().saveAll(reverseAll(dtos)));
    }

    public void delete(DTO entity, String deletedBy) {
        DtoControllerLogger.info(this.getClass().getName(), "Entity '{}' deleted by '{}'.", entity, deletedBy);
        getProvider().delete(getConverter().reverse(entity));
    }

    public void deleteAll() {
        getProvider().deleteAll();
    }

    public long count() {
        return getProvider().count();
    }

    public DTO get(Long id) {
        final ENTITY entity = getProvider().get(id).orElseThrow(() -> new NotFoundException(getClass(), "Entity with id '" + id + "' not found.",
                ExceptionType.INFO));
        return convert(entity);
    }

    public List<DTO> get() {
        return convertAll(getProvider().findByCreatedBy());
    }

    public void deleteById(Long id) {
        getProvider().deleteById(id);
    }

}
