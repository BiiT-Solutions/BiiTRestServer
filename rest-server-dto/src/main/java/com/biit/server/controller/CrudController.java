package com.biit.server.controller;

/*-
 * #%L
 * Rest Server DTOs Tools
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import com.biit.logger.ExceptionType;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.exceptions.NotFoundException;
import com.biit.server.logger.DtoControllerLogger;
import com.biit.server.persistence.entities.CreatedElement;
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
public abstract class CrudController<ENTITY extends CreatedElement, DTO extends CreatedElementDTO, REPOSITORY extends JpaRepository<ENTITY, Long>,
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
        if (dto.getCreatedBy() == null && creatorName != null) {
            dto.setCreatedBy(creatorName);
        }
        validate(dto);
        final DTO dtoStored = convert(super.getProvider().save(getConverter().reverse(dto)));
        DtoControllerLogger.info(this.getClass(), "Entity '{}' created by '{}'.", dtoStored, creatorName);
        return dtoStored;
    }

    @Transactional
    public List<DTO> create(Collection<DTO> dtos, String creatorName) {
        validate(dtos);
        final List<DTO> dtoStored = convertAll(super.getProvider().saveAll(reverseAll(dtos)));
        DtoControllerLogger.info(this.getClass(), "'{}' entities created by '{}'.", dtoStored.size(), creatorName);
        return dtoStored;
    }

    public void delete(DTO entity, String deletedBy) {
        DtoControllerLogger.info(this.getClass(), "Entity '{}' deleted by '{}'.", entity, deletedBy);
        getProvider().delete(getConverter().reverse(entity));
    }

    public void deleteAll(String deletedBy) {
        DtoControllerLogger.info(this.getClass(), "All Entities deleted by '{}'.", deletedBy);
        getProvider().deleteAll();
    }

    public long count() {
        return getProvider().count();
    }

    public DTO get(Long id) {
        final ENTITY entity = getProvider().get(id).orElseThrow(() -> new NotFoundException(getClass(), "Entity with id '" + id + "' not found.",
                ExceptionType.INFO));
        DtoControllerLogger.debug(this.getClass(), "Entity '{}' retrieved.", entity);
        return convert(entity);
    }

    public List<DTO> get() {
        return convertAll(getProvider().findAll());
    }

    public void deleteById(Long id) {
        getProvider().deleteById(id);
    }

}
