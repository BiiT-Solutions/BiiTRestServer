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
import com.biit.server.persistence.repositories.CreatedElementRepository;
import com.biit.server.providers.CreatedElementProvider;
import com.biit.server.providers.StorableObjectProvider;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public abstract class CreatedElementController<
        ENTITY extends CreatedElement, KEY, DTO extends CreatedElementDTO,
        REPOSITORY extends CreatedElementRepository<ENTITY, KEY>,
        PROVIDER extends CreatedElementProvider<ENTITY, KEY, REPOSITORY>,
        CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>>
        extends SimpleController<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER> {

    private IUserOrganizationProvider<? extends IUserOrganization> userOrganizationProvider;

    protected CreatedElementController(PROVIDER provider, CONVERTER converter,
                                       List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProviders) {
        super(provider, converter);
        if (!userOrganizationProviders.isEmpty()) {
            this.userOrganizationProvider = userOrganizationProviders.get(0);
        }
    }

    //OrganizationController on UseManager cannot set itself on the constructor. So a setter is required.
    public void setUserOrganizationProvider(IUserOrganizationProvider<? extends IUserOrganization> userOrganizationProvider) {
        this.userOrganizationProvider = userOrganizationProvider;
    }

    @Transactional
    public DTO update(DTO dto, String updaterName) {
        dto.setUpdatedBy(updaterName);
        validate(dto);
        return convert(super.getProvider().save(getConverter().reverse(dto)));
    }


    @Transactional
    public DTO create(DTO dto, String creatorName) {
        if (dto.getCreatedBy() == null && creatorName != null) {
            dto.setCreatedBy(creatorName);
        }
        if (dto.getCreatedOn() == null && creatorName != null) {
            final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(creatorName);
            if (organizations.size() == 1) {
                dto.setCreatedOn(organizations.iterator().next().getName());
            }
        }
        validate(dto);
        final DTO dtoStored = convert(super.getProvider().save(getConverter().reverse(dto)));
        DtoControllerLogger.info(this.getClass(), "Entity '{}' created by '{}'.", dtoStored, creatorName);
        return dtoStored;
    }


    @Transactional
    public List<DTO> create(Collection<DTO> dtos, String creatorName) {
        dtos.forEach(dto -> {
            if (dto.getCreatedBy() == null && creatorName != null) {
                dto.setCreatedBy(creatorName);
            }
            if (dto.getCreatedOn() == null && creatorName != null) {
                final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(creatorName);
                if (organizations.size() == 1) {
                    dto.setCreatedOn(organizations.iterator().next().getName());
                }
            }
        });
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

    public void deleteById(KEY id, String deletedBy) {
        DtoControllerLogger.warning(this.getClass(), "Deleting entity with id '{}' by '{}'.", id, deletedBy);
        getProvider().deleteById(id);
    }

    public long count() {
        return getProvider().count();
    }

    public long countByUserOrganizations(String requester) {
        final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(requester);
        return getProvider().count(organizations.stream().map(IUserOrganization::getName).toList());
    }

    public DTO get(KEY id) {
        final ENTITY entity = getProvider().get(id).orElseThrow(() -> new NotFoundException(getClass(), "Entity with id '" + id + "' not found.",
                ExceptionType.INFO));
        DtoControllerLogger.debug(this.getClass(), "Entity '{}' retrieved.", entity);
        return convert(entity);
    }


    public List<DTO> get(Collection<KEY> ids) {
        return convertAll(getProvider().findByIdIn(ids));
    }


    public List<DTO> get() {
        return get(0, StorableObjectProvider.DEFAULT_PAGE_SIZE);
    }


    public List<DTO> get(int page, int size) {
        final List<ENTITY> entities = getProvider().findAll(page, size);
        DtoControllerLogger.debug(this.getClass(), "'{}' entities retrieved.", entities.size());
        return convertAll(entities);
    }

    /**
     * Gets all elements that has an organization where the requested pertains to, on the createdOn field.
     *
     * @param page      for pagination.
     * @param size      for pagination.
     * @param requester who is requesting for the elements.
     * @return
     */
    public List<DTO> getByUserOrganization(int page, int size, String requester) {
        final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(requester);
        final List<ENTITY> entities = getProvider().findAll(page, size, organizations.stream().map(IUserOrganization::getName).toList());
        DtoControllerLogger.debug(this.getClass(), "'{}' entities retrieved.", entities.size());
        return convertAll(entities);
    }

    public List<DTO> getByIdsAndOrganization(Collection<KEY> ids, String requester) {
        final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(requester);
        return convertAll(getProvider().findByIdIn(ids, organizations.stream().map(IUserOrganization::getName).toList()));
    }


    public List<DTO> getByCreatedBy(String createdBy) {
        final List<ENTITY> entities = getProvider().findByCreatedBy(createdBy);
        DtoControllerLogger.debug(this.getClass(), "'{}' entities from '{}' retrieved.", entities.size(), createdBy);
        return convertAll(entities);
    }

    public List<DTO> getByCreatedByInUserOrganizations(String createdBy, String requester) {
        final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(requester);
        final List<ENTITY> entities = getProvider().findByCreatedBy(createdBy, organizations.stream().map(IUserOrganization::getName).toList());
        DtoControllerLogger.debug(this.getClass(), "'{}' entities retrieved.", entities.size());
        return convertAll(entities);
    }

    public long countByCreatedBy(String createdBy) {
        return getProvider().countByCreatedBy(createdBy);
    }

    public long countByCreatedByInUserOrganizations(String createdBy, String requester) {
        final Collection<? extends IUserOrganization> organizations = userOrganizationProvider.findByUsername(requester);
        return getProvider().countByCreatedBy(createdBy, organizations.stream().map(IUserOrganization::getName).toList());
    }

    public List<DTO> getByUpdatedBy(String updatedBy) {
        final List<ENTITY> entities = getProvider().findByUpdatedBy(updatedBy);
        DtoControllerLogger.debug(this.getClass(), "'{}' entities updated by '{}' retrieved.", entities.size(), updatedBy);
        return convertAll(entities);
    }

    public long countByUpdatedBy(String updatedBy) {
        return getProvider().countByUpdatedBy(updatedBy);
    }

    public List<DTO> findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return convertAll(getProvider().findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(lowerBound, upperBound));
    }

    public long countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return getProvider().countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(lowerBound, upperBound);
    }

    public List<DTO> findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return convertAll(getProvider().findAllByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(lowerBound, upperBound));
    }

    public long countByUpdatedAtGreaterThanEqualAndUpdatedAtLessThanEqual(LocalDateTime lowerBound, LocalDateTime upperBound) {
        return getProvider().countByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(lowerBound, upperBound);
    }

    public List<DTO> getByCreatedOn(String createdOn) {
        final List<ENTITY> entities = getProvider().findByCreatedOn(createdOn);
        DtoControllerLogger.debug(this.getClass(), "'{}' entities created on '{}' retrieved.", entities.size(), createdOn);
        return convertAll(entities);
    }

    public long countByCreatedOn(String createdOn) {
        return getProvider().countByCreatedOn(createdOn);
    }
}
