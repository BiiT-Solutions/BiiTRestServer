package com.biit.server.security.model;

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

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Locale;

public interface IAuthenticatedUser extends UserDetails {
    Collection<? extends GrantedAuthority> getAuthorities();

    String getUID();

    String getUsername();

    String getFullName();

    String getMobilePhone();

    String getEmailAddress();

    void setPassword(String newPassword);

    String getName();

    String getLastname();

    boolean isAccountExpired();

    LocalDateTime getAccountExpirationTime();

    Locale getLocale();

    String getCreatedBy();

    LocalDateTime getCreatedAt();

    String getExternalReference();
}
