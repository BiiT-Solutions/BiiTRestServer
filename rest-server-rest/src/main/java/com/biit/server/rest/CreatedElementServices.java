package com.biit.server.rest;

/*-
 * #%L
 * Rest Server Rest Tools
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

import com.biit.server.controller.CreatedElementController;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.persistence.entities.CreatedElement;
import com.biit.server.persistence.repositories.CreatedElementRepository;
import com.biit.server.providers.CreatedElementProvider;
import com.biit.server.providers.StorableObjectProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Very basic REST endpoints with a database access.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 * @param <CONTROLLER>
 */
public abstract class CreatedElementServices<
        ENTITY extends CreatedElement, KEY, DTO extends CreatedElementDTO,
        REPOSITORY extends CreatedElementRepository<ENTITY, KEY>,
        PROVIDER extends CreatedElementProvider<ENTITY, KEY, REPOSITORY>,
        CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>,
        CONTROLLER extends CreatedElementController<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER>
        > extends SimpleServices<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER, CONTROLLER> {

    @Autowired
    private SecurityService securityService;

    protected CreatedElementServices(CONTROLLER controller) {
        super(controller);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Gets an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public DTO get(@Parameter(description = "Id of an existing application", required = true) @PathVariable("id") KEY id,
                   Authentication authentication, HttpServletRequest request) {
        final DTO dto = getController().get(id);
        canBeDoneByDifferentUsers(dto.getCreatedBy(), authentication);
        return dto;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Gets all entities that have these ids", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/ids", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAllByBody(@RequestBody Collection<KEY> ids, Authentication authentication, HttpServletRequest request) {
        if (isOrganizationAdminAction(authentication)) {
            return getController().getByIdsAndOrganization(ids, authentication.getName());
        }
        return getController().get(ids);
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Gets all entities that have these ids", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/ids", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAll(@RequestParam Collection<KEY> ids,
                            Authentication authentication, HttpServletRequest request) {
        if (isOrganizationAdminAction(authentication)) {
            return getController().getByIdsAndOrganization(ids, authentication.getName());
        }
        return getController().get(ids);
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Deletes an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public void delete(@Parameter(description = "Id of an existing application", required = true) @PathVariable("id") KEY id,
                       Authentication authentication, HttpServletRequest request) {
        if (isOrganizationAdminAction(authentication)) {
            final DTO dto = getController().get(id);
            canBeDoneByOrganizationAdmin(dto, authentication);
        }
        getController().deleteById(id, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Gets all", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAll(@RequestParam(name = "page", defaultValue = "0") Optional<Integer> page,
                            @RequestParam(name = "size", defaultValue = StorableObjectProvider.MAX_PAGE_SIZE + "") Optional<Integer> size,
                            Authentication authentication, HttpServletRequest request) {
        if (isOrganizationAdminAction(authentication)) {
            return getController().getByUserOrganization(page.orElse(0), size.orElse(StorableObjectProvider.MAX_PAGE_SIZE), authentication.getName());
        }
        return getController().get(page.orElse(0), size.orElse(StorableObjectProvider.MAX_PAGE_SIZE));
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Gets all created by the currently authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/created-by/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAllCreatedByYourself(Authentication authentication, HttpServletRequest request) {
        return getController().getByCreatedBy(authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Counts all created by the currently authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/created-by/me/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public long countAllByYourself(Authentication authentication, HttpServletRequest request) {
        return getController().countByCreatedBy(authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Gets all created by the selected user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/created-by/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAllCreatedBy(
            @Parameter(description = "The elements created by this user ", required = true) @PathVariable("username") String username,
            Authentication authentication, HttpServletRequest request) {
        canBeDoneByDifferentUsers(username, authentication);
        if (isOrganizationAdminAction(authentication)) {
            return getController().getByCreatedByInUserOrganizations(username, authentication.getName());
        }
        return getController().getByCreatedBy(username);
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Counts all created by the selected user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/created-by/{username}/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public long countAllByCreatedBy(@Parameter(description = "The elements created by this user ", required = true) @PathVariable("username") String username,
                                    Authentication authentication, HttpServletRequest request) {
        canBeDoneByDifferentUsers(username, authentication);
        if (isOrganizationAdminAction(authentication)) {
            return getController().countByCreatedByInUserOrganizations(username, authentication.getName());
        }
        return getController().countByCreatedBy(username);
    }


    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Counts all entities.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public long count(Authentication authentication, HttpServletRequest request) {
        if (isOrganizationAdminAction(authentication)) {
            return getController().countByUserOrganizations(authentication.getName());
        }
        return getController().count();
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Deletes an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping(value = "/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public void delete(@RequestBody DTO dto, Authentication authentication, HttpServletRequest request) {
        canBeDoneByOrganizationAdmin(dto, authentication);
        getController().delete(dto, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Updates an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public DTO update(@RequestBody DTO dto, Authentication authentication, HttpServletRequest request) {
        return getController().update(dto, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Find all elements created within a range.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @GetMapping(value = "/range", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<DTO> findByCreatedAt(
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            @Parameter(description = "Elements since the selected date", example = "2023-01-01T00:00:00.00Z")
            @RequestParam(value = "from", required = false) OffsetDateTime from,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            @Parameter(description = "Elements until the selected date", example = "2023-01-31T23:59:59.99Z")
            @RequestParam(value = "to", required = false) OffsetDateTime to,
            Authentication authentication, HttpServletRequest request) {
        return getController().findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(
                from != null ? LocalDateTime.ofInstant(from.toInstant(), ZoneId.systemDefault()) : null,
                to != null ? LocalDateTime.ofInstant(to.toInstant(), ZoneId.systemDefault()) : null
        );
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege,"
            + "@securityService.organizationAdminPrivilege)")
    @Operation(summary = "Find all elements from 'created on' property.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @GetMapping(value = "/created-on/{createdOn}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<DTO> findByCreatedAt(
            @Parameter(description = "Where this entity has been created.", required = true) @PathVariable("createdOn") String createdOn,
            Authentication authentication, HttpServletRequest request) {
        return getController().getByCreatedOn(createdOn);
    }


    /**
     * Checks if this service is called by an organization administrator, so a restricted set of data must be shown.
     *
     * @param authentication User authentication.
     * @return true if the action is requested by an organization admin.
     */
    protected boolean isOrganizationAdminAction(Authentication authentication) {
        final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        if (grantedAuthorities.contains(securityService.getAdminPrivilege()) || grantedAuthorities.contains(securityService.getEditorPrivilege())) {
            return false;
        }
        return grantedAuthorities.contains(securityService.getOrganizationAdminPrivilege());
    }


    /**
     * Checks if the user has the roles to perform an action for a different user that himself.
     *
     * @param dto            Element to check.
     * @param authentication the Authentication obtained from the JWT token.
     */
    protected void canBeDoneByOrganizationAdmin(DTO dto, Authentication authentication) {
        this.securityService.canBeDoneByOrganizationAdmin(dto, authentication);
    }


    /**
     * Checks if the organization is allowed for the user and return a suggested organization name if not.
     *
     * @param organization
     * @param authentication
     * @param otherAuthoritiesAllowed
     * @return
     */
    public String isAllowedOrganization(String organization, Authentication authentication, String... otherAuthoritiesAllowed) {
        return securityService.isAllowedOrganization(organization, authentication, otherAuthoritiesAllowed);
    }
}
