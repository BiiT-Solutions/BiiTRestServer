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

import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.ElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.persistence.entities.Element;
import com.biit.server.persistence.repositories.ElementRepository;
import com.biit.server.providers.ElementProvider;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;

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
public abstract class ElementController<ENTITY extends Element<KEY>, KEY, DTO extends ElementDTO<KEY>, REPOSITORY extends ElementRepository<ENTITY, KEY>,
        PROVIDER extends ElementProvider<ENTITY, KEY, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends CreatedElementController<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER> {

    protected ElementController(PROVIDER provider, CONVERTER converter,
                                List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProvider) {
        super(provider, converter, userOrganizationProvider);
    }


    /**
     * Used when the id is a parameter that can be updated. If the id is updated, two instances are generated.
     *
     * @param dto         the element to update.
     * @param oldId       previous id to delete the old instance.
     * @param updaterName who has updated it.
     * @return the updated entity.
     */
    @Transactional
    public DTO replace(DTO dto, KEY oldId, String updaterName) {
        dto.setUpdatedBy(updaterName);
        validate(dto);
        final DTO updatedEntity = convert(super.getProvider().save(getConverter().reverse(dto)));
        if (!Objects.equals(updatedEntity.getId(), oldId)) {
            deleteById(oldId, updaterName);
        }
        return updatedEntity;
    }

}
