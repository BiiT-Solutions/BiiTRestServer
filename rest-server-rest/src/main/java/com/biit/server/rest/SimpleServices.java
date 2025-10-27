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

import com.biit.server.controller.SimpleController;
import com.biit.server.controller.converters.SimpleConverter;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Very basic REST endpoints that not required a database access.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 * @param <CONTROLLER>
 */
public abstract class SimpleServices<ENTITY, DTO, PROVIDER,
        CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends SimpleConverter<ENTITY, DTO, CONVERTER_REQUEST>,
        CONTROLLER extends SimpleController<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER>> {

    public static final int MAX_FIELD_LENGTH = 255;
    public static final int MAX_NORMAL_FIELD_LENGTH = 50;
    public static final int MAX_SMALL_FIELD_LENGTH = 20;
    public static final int MIN_FIELD_LENGTH = 3;

    private final CONTROLLER controller;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProvider;

    protected SimpleServices(CONTROLLER controller) {
        this.controller = controller;
    }

    public CONTROLLER getController() {
        return controller;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege, @securityService.organizationAdminPrivilege)")
    @Operation(summary = "Creates an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public DTO add(@Valid @RequestBody DTO dto, Authentication authentication, HttpServletRequest request) {
        return getController().create(dto, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Creates a set of entities.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<DTO> add(@Valid @RequestBody Collection<DTO> dtos, Authentication authentication, HttpServletRequest request) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }
        return getController().create(dtos, authentication.getName());
    }


    /**
     * Checks if the user has the roles to perform an action for a different user that himself.
     *
     * @param userNames      A list of users involved on the action. All must be allowed to allow the action.
     * @param authentication the Authentication obtained from the JWT token.
     */
    protected void canBeDoneByDifferentUsers(Collection<String> userNames, Authentication authentication) {
        this.securityService.canBeDoneByDifferentUsers(userNames, authentication);
    }


    /**
     * Checks if the user has the roles to perform an action for a different user that himself.
     *
     * @param userName       The user to check. Null for no user selection.
     * @param authentication the Authentication obtained from the JWT token.
     */
    protected void canBeDoneByDifferentUsers(String userName, Authentication authentication) {
        this.securityService.canBeDoneByDifferentUsers(userName, authentication);
    }


    /**
     * Checks if a user can perform operations in an organization.
     * A user can perform any operation if he has a role that allows it (admin) or is the organization admin from this organization.
     *
     * @param organizationName         the organization to check.
     * @param authentication           Credentials from the user that has consumed the endpoint.
     * @param otherAuthoritiesAllowed  authorities that skips the check as have admin permissions.
     */
    public void checkHasOrganizationAdminAccess(String organizationName, Authentication authentication,
                                                String... otherAuthoritiesAllowed) {
        this.securityService.checkHasOrganizationAdminAccess(organizationName, authentication, otherAuthoritiesAllowed);
    }
}
