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

import com.biit.server.security.model.IUserOrganization;

import java.util.Collection;

public interface IUserOrganizationProvider<O extends IUserOrganization> {

    /**
     * Return an organizations from its name
     *
     * @param name the name of the organization.
     * @return a user.
     */
    O findByName(String name);

    /**
     * Return all organizations from a user
     *
     * @param username the user to find.
     * @return a user.
     */
    Collection<O> findByUsername(String username);

    /**
     * Return all organizations from a user
     *
     * @param uid the user to find.
     * @return a user.
     */
    Collection<O> findByUserUID(String uid);
}
