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

import com.biit.server.security.model.IAuthenticatedUser;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface IAuthenticatedUserProvider<U extends IAuthenticatedUser> {

    /**
     * Return a user with all granted authorities
     *
     * @param username the user to find.
     * @return a user.
     */
    Optional<U> findByUsername(String username);

    /**
     * Return a user with all granted authorities
     *
     * @param email the user's email.
     * @return a user.
     */
    Optional<U> findByEmailAddress(String email);

    /**
     * Return a user where the granted authorities are referring to a specific application.
     *
     * @param username        the user to find.
     * @param applicationName the application that hosts the group.
     * @return a user.
     */
    Optional<U> findByUsername(String username, String applicationName);

    /**
     * Return a user where the granted authorities are referring to a specific application.
     *
     * @param email           the user's email.
     * @param applicationName the application that hosts the group.
     * @return a user.
     */
    Optional<U> findByEmailAddress(String email, String applicationName);

    Optional<U> findByUID(String uniqueId);

    U create(CreateUserRequest createUserRequest, String createdBy);

    U updatePassword(String username, String oldPassword, String newPassword, String updatedBy);

    String getPassword(String username);

    String getPasswordByUid(String uid);

    U updateUser(CreateUserRequest request, String updatedBy);

    long count();

    Collection<U> findAll();

    Collection<U> findAll(int page, int size);

    boolean deleteUser(String currentUser, String username);

    boolean delete(IAuthenticatedUser authenticatedUser);

    Set<String> getRoles(String username, String applicationName);

    Optional<U> findByExternalReference(String externalReference);
}
