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

import com.biit.server.security.exceptions.InvalidUserException;
import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CreateUserRequest {
    private String uniqueId;
    private String username;
    private String email;
    @JsonAlias({"firstname", "name"})
    private String firstname;
    @JsonAlias({"lastname", "familyName", "surname"})
    private String lastname;
    private String password;
    private String organization;
    private String team;
    private Set<String> authorities;
    private String externalReference;

    public CreateUserRequest() {
        super();
    }

    public CreateUserRequest(String username, String password, String... authorities) {
        this(username, null, "", "", password, authorities);
    }

    public CreateUserRequest(String username, String email, String firstname, String lastname, String password, String... authorities) {
        this();
        setUsername(username);
        setFirstname(firstname);
        setLastname(lastname);
        setPassword(password);
        setEmail(email);
        final Set<String> authoritiesAsSet = new HashSet<>();
        if (authorities != null) {
            Collections.addAll(authoritiesAsSet, authorities);
        }
        setAuthorities(authoritiesAsSet);
    }

    public String getUsername() {
        if (username == null) {
            return null;
        }
        //Not allowing white spaces on the username.
        if (username.trim().contains(" ")) {
            throw new InvalidUserException(this.getClass(), "Username cannot have white spaces!");
        }
        return username.trim();
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(String uniqueId) {
        this.uniqueId = uniqueId;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public String getFullName() {
        if (getFirstname() != null) {
            if (getLastname() != null) {
                return getFirstname() + " " + getLastname();
            }
            return getFirstname();
        } else if (getLastname() != null) {
            return getLastname();
        }
        return null;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(Set<String> authorities) {
        this.authorities = authorities;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }
}
