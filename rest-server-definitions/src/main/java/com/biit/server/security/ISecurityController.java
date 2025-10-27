package com.biit.server.security;

/*-
 * #%L
 * Rest Server Definitions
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

import com.biit.server.security.exceptions.ActionNotAllowedException;

import java.util.UUID;

/**
 * Checks extra permissions that cannot be controlled with basic Spring security.
 */
public interface ISecurityController {

    /**
     * Checks if a user has at least one required role to perform an action. Used for backend service roles where
     * applicationName and backend service name are equals.
     *
     * @param jwtUserName   user logged in.
     * @param userToCheck   user to read data from.
     * @param requiredRoles roles needed to perform the action.
     */
    void checkIfCanSeeUserData(String jwtUserName, UUID userToCheck, String... requiredRoles)
            throws ActionNotAllowedException;

    /**
     * Checks if a user has at least one required role to perform an action. Is using current application for roles.
     *
     * @param applicationName the application where the roles must be checked.
     * @param jwtUserName     user logged in.
     * @param userToCheck     user to read data from.
     * @param requiredRoles   roles needed to perform the action.
     */
    void checkIfCanSeeUserData(String applicationName, String jwtUserName, UUID userToCheck, String... requiredRoles)
            throws ActionNotAllowedException;

    /**
     * Checks if a user has at least one required role to perform an action.
     *
     * @param backendServiceName the backend service where the roles are obtained.
     * @param applicationName    the application where the roles must be checked.
     * @param jwtUserName        user logged in.
     * @param userToCheck        user to read data from.
     * @param requiredRoles      roles needed to perform the action.
     */
    void checkIfCanSeeUserData(String applicationName, String backendServiceName, String jwtUserName, UUID userToCheck, String... requiredRoles)
            throws ActionNotAllowedException;
}
