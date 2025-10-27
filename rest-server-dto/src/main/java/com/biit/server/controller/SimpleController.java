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

import com.biit.server.controller.converters.SimpleConverter;
import com.biit.server.controllers.models.Validates;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.exceptions.ValidateBadRequestException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


/**
 * SimpleController includes all operations that not require a repository to be performed.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 */
public abstract class SimpleController<ENTITY, DTO, PROVIDER,
        CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends SimpleConverter<ENTITY, DTO, CONVERTER_REQUEST>> implements Validates<DTO> {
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
        return getConverter().convertAll(entities.stream().map(this::createConverterRequest).toList());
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
