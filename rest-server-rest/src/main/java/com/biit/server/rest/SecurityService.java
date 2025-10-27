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


import com.biit.database.encryption.SHA512HashGenerator;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.rest.logger.RestLogger;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.exceptions.ActionNotAllowedException;
import com.biit.server.security.model.IUserOrganization;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.server.MethodNotAllowedException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

//@Service
public class SecurityService {

    private final List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProviders;

    public SecurityService(List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProviders) {
        this.userOrganizationProviders = userOrganizationProviders;
    }

    public String getViewerPrivilege() {
        return "VIEWER";
    }

    public String getAdminPrivilege() {
        return "ADMIN";
    }

    public String getEditorPrivilege() {
        return "EDITOR";
    }

    public String getTokenPrivilege() {
        return "TOKEN";
    }

    public String getOrganizationAdminPrivilege() {
        return "ORGANIZATION_ADMIN";
    }

    public void canBeDoneByOrganizationAdmin(CreatedElementDTO dto, Authentication authentication) {
        final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        if (grantedAuthorities.contains(getAdminPrivilege())) {
            return;
        }
        if (userOrganizationProviders.isEmpty()) {
            throw new ActionNotAllowedException(this.getClass(), "System cannot retrieve organizations from users.");
        }
        if (grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
            RestLogger.debug(this.getClass(), "Checking organization admin user privileges '{}'.", grantedAuthorities);
            final Collection<? extends IUserOrganization> editorOrganizations = userOrganizationProviders.get(0).findByUsername(authentication.getName());
            for (IUserOrganization organization : editorOrganizations) {
                if (Objects.equals(SHA512HashGenerator.createHash(organization.getName()), dto.getCreatedOn())) {
                    RestLogger.debug(this.getClass(), "Item '{}' has createdOn '{}'.", dto, dto.getCreatedOn());
                    return;
                }
            }
            RestLogger.debug(this.getClass(), "Item '{}' on '{}' does not belong to any organization '{}'.", dto, dto.getCreatedOn(), editorOrganizations);
        }
        RestLogger.warning(this.getClass(), "User '{}' cannot get information from dto.", authentication.getName());
        throw new ActionNotAllowedException(this.getClass(), "You are not allowed interact with this element.");
    }


    public void canBeDoneByOrganizationAdmin(String createdOn, Authentication authentication) {
        final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        if (grantedAuthorities.contains(getAdminPrivilege())) {
            return;
        }
        if (userOrganizationProviders.isEmpty()) {
            throw new ActionNotAllowedException(this.getClass(), "System cannot retrieve organizations from users.");
        }
        if (grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
            RestLogger.debug(this.getClass(), "Checking organization admin user privileges '{}'.", grantedAuthorities);
            final Collection<? extends IUserOrganization> editorOrganizations = userOrganizationProviders.get(0).findByUsername(authentication.getName());
            for (IUserOrganization organization : editorOrganizations) {
                if (Objects.equals(SHA512HashGenerator.createHash(organization.getName()), createdOn)) {
                    RestLogger.debug(this.getClass(), "Item has createdOn '{}'.", createdOn);
                    return;
                }
            }
            RestLogger.debug(this.getClass(), "Item on '{}' does not belong to any organization '{}'.",
                    createdOn, editorOrganizations);

        }
        RestLogger.warning(this.getClass(), "User '{}' cannot get information from this entity.", authentication.getName());
        throw new ActionNotAllowedException(this.getClass(), "You are not allowed interact with this element.");
    }


    /***
     * Admin, Editors, and Organization Admins (if the user is from its own organization) can edit other users.
     * @param userNames  All the users to check. All must be allowed to succeed.
     * @param authentication Credentials of the user that wants to change the user.
     */
    public void canBeDoneByDifferentUsers(Collection<String> userNames, Authentication authentication) {
        if (userNames != null && !userNames.isEmpty() && (userNames.size() > 1 || !Objects.equals(userNames.iterator().next(), authentication.getName()))) {
            final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            if (!grantedAuthorities.contains(getAdminPrivilege()) && !grantedAuthorities.contains(getEditorPrivilege())
                    && !grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
                if (userOrganizationProviders.isEmpty()) {
                    throw new ActionNotAllowedException(this.getClass(), "System cannot retrieve organizations from users.");
                }
                //Must be an org admin if it is nothing else.
                if (!grantedAuthorities.contains(getAdminPrivilege()) && !grantedAuthorities.contains(getEditorPrivilege())) {
                    final Collection<? extends IUserOrganization> editorOrganizations =
                            userOrganizationProviders.get(0).findByUsername(authentication.getName());
                    for (String userName : userNames) {
                        final Collection<? extends IUserOrganization> userOrganizations = userOrganizationProviders.get(0).findByUsername(userName);
                        userOrganizations.retainAll(editorOrganizations);
                        if (userOrganizations.isEmpty()) {
                            RestLogger.warning(this.getClass(), "User '{}' cannot get information from '{}' on a different organization.",
                                    authentication.getName(), userName);
                            throw new MethodNotAllowedException("You are not allowed to search information from other users.", null);
                        }
                    }
                }
                RestLogger.warning(this.getClass(), "User '{}' cannot get information from '{}'.", authentication.getName(), userNames.iterator().next());
                throw new MethodNotAllowedException("You are not allowed to search information from other users.", null);
            }
        }
    }


    /***
     * Admin, Editors, and Organization Admins (if the user is from its own organization) can edit other users.
     * @param userName  User to change by username.
     * @param authentication Credentials of the user that wants to change the user.
     */
    public void canBeDoneByDifferentUsers(String userName, Authentication authentication) {
        if (userName != null && !Objects.equals(userName, authentication.getName())) {
            final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            if (!grantedAuthorities.contains(getAdminPrivilege()) && !grantedAuthorities.contains(getEditorPrivilege())
                    && !grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
                if (userOrganizationProviders.isEmpty()) {
                    throw new ActionNotAllowedException(this.getClass(), "System cannot retrieve organizations from users.");
                }
                //Must be an org admin if is nothing else.
                if (!grantedAuthorities.contains(getAdminPrivilege()) && !grantedAuthorities.contains(getEditorPrivilege())) {
                    final Collection<? extends IUserOrganization> userOrganizations = userOrganizationProviders.get(0).findByUsername(userName);
                    final Collection<? extends IUserOrganization> editorOrganizations =
                            userOrganizationProviders.get(0).findByUsername(authentication.getName());
                    userOrganizations.retainAll(editorOrganizations);
                    if (userOrganizations.isEmpty()) {
                        RestLogger.warning(this.getClass(), "User '{}' cannot get information from '{}' on a different organization.",
                                authentication.getName(), userName);
                        throw new MethodNotAllowedException("You are not allowed to search information from other users.", null);
                    }
                }
                RestLogger.warning(this.getClass(), "User '{}' cannot get information from '{}'.", authentication.getName(), userName);
                throw new MethodNotAllowedException("You are not allowed to search information from other users.", null);
            }
        }
    }

    /**
     * Checks if a user can perform operations in an organization.
     * A user can perform any operation if he has a role that allows it (admin) or is the organization admin from this organization.
     *
     * @param organizationName        the organization to check.
     * @param authentication          Credentials from the user that has consumed the endpoint.
     * @param otherAuthoritiesAllowed authorities that skips the check as have admin permissions.
     */
    public void checkHasOrganizationAdminAccess(String organizationName, Authentication authentication,
                                                String... otherAuthoritiesAllowed) {
        final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        //If it has any other allowed authority, skip.
        if (!Collections.disjoint(Arrays.asList(otherAuthoritiesAllowed), grantedAuthorities)) {
            return;
        }

        //No organization admin.
        if (!grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
            throw new MethodNotAllowedException("You are not allowed to interact with organization '" + organizationName + "'.", null);
        }

        if (userOrganizationProviders.isEmpty()) {
            throw new ActionNotAllowedException(this.getClass(), "System cannot retrieve organizations from users.");
        }


        //Is organization admin from the correct organization.
        final Collection<? extends IUserOrganization> adminOrganizations = userOrganizationProviders.get(0).findByUsername(authentication.getName());
        if (organizationName == null || !adminOrganizations.stream().map(IUserOrganization::getName).toList().contains(organizationName)) {
            throw new MethodNotAllowedException("You are not allowed to interact with organization '" + organizationName + "'.", null);
        }
    }


    /**
     * Gets an organization if a user must operate only on this organization.
     *
     * @param authentication          Credentials from the user that has consumed the endpoint.
     * @param otherAuthoritiesAllowed authorities that skips the check as have admin permissions.
     * @return null if a specific organization is not required. The organization otherwise.
     */
    public IUserOrganization getRequiredUserOrganization(Authentication authentication,
                                                         String... otherAuthoritiesAllowed) {
        final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        //If it has any other allowed authority, skip.
        if (!Collections.disjoint(Arrays.asList(otherAuthoritiesAllowed), grantedAuthorities)) {
            return null;
        }

        if (userOrganizationProviders.isEmpty()) {
            throw new ActionNotAllowedException(this.getClass(), "System cannot retrieve organizations from users.");
        }

        //Is organization admin from the correct organization.
        final Collection<? extends IUserOrganization> adminOrganizations = userOrganizationProviders.get(0).findByUsername(authentication.getName());
        return adminOrganizations.iterator().next();
    }


    public void checkCreatedOn(CreatedElementDTO elementDTO, Authentication authentication,
                               String... otherAuthoritiesAllowed) {
        checkHasOrganizationAdminAccess(elementDTO.getCreatedOn(), authentication, otherAuthoritiesAllowed);

        if (!userOrganizationProviders.isEmpty() && elementDTO.getCreatedOn() == null) {
            final List<? extends IUserOrganization> organizations = new ArrayList<>(userOrganizationProviders.get(0).findByUsername(authentication.getName()));
            if (!organizations.isEmpty()) {
                RestLogger.warning(this.getClass(), "Correcting createdOn from '{}' to '{}'.",
                        elementDTO.getCreatedOn(), organizations.get(0).getName());
                elementDTO.setCreatedOn(organizations.get(0).getName());
            }
        }
    }


    /**
     * Checks if the organization is allowed for the user and return a suggested organization name if not.
     *
     * @param organization
     * @param authentication
     * @param otherAuthoritiesAllowed
     * @return
     */
    public String isAllowedOrganization(String organization, Authentication authentication,
                                        String... otherAuthoritiesAllowed) {
        if (userOrganizationProviders != null && !userOrganizationProviders.isEmpty()) {
            if (organization != null) {
                checkHasOrganizationAdminAccess(organization, authentication, otherAuthoritiesAllowed);
            } else {
                //Get the recommended organization if the user does not have permissions to see other organizations.
                final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
                if (Collections.disjoint(Arrays.asList(otherAuthoritiesAllowed), grantedAuthorities)) {
                    final IUserOrganization userOrganization = getRequiredUserOrganization(authentication, otherAuthoritiesAllowed);
                    if (userOrganization != null) {
                        return userOrganization.getName();
                    }
                }
            }
        }
        return organization;
    }
}
