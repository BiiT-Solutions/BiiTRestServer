package com.biit.server.client.user;

/*-
 * #%L
 * Rest Server Security Client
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
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Locale;

public class AuthenticatedUser implements IAuthenticatedUser {

    @Serial
    private static final long serialVersionUID = -2999439226049751260L;

    private String password;
    private String userName;
    private String name;
    private String lastname;
    private String uid;
    private String mobilePhone;
    @JsonIgnore
    private Collection<? extends GrantedAuthority> authorities;
    private boolean accountExpired = false;
    private Locale locale;
    private String createdBy;
    private LocalDateTime createdAt;
    private String externalReference;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(Collection<? extends GrantedAuthority> authorities) {
        this.authorities = authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String getUsername() {
        return userName;
    }

    public void setUsername(String username) {
        this.userName = username;
    }

    @Override
    public String getFullName() {
        if (getName() != null) {
            if (getLastname() != null) {
                return getName() + " " + getLastname();
            }
            return getName();
        } else if (getLastname() != null) {
            return getLastname();
        }
        return null;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getLastname() {
        return lastname;
    }

    public void setAccountExpired(boolean accountExpired) {
        this.accountExpired = accountExpired;
    }

    @Override
    public boolean isAccountExpired() {
        return accountExpired;
    }

    @Override
    public LocalDateTime getAccountExpirationTime() {
        return LocalDateTime.now().plusHours(1);
    }


    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    @Override
    public String getUID() {
        return uid;
    }

    public void setUID(String uid) {
        this.uid = uid;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public String getUserName() {
        return getUsername();
    }

    public void setUserName(String userName) {
        setUsername(userName);
    }

    @Override
    public String getMobilePhone() {
        return mobilePhone;
    }

    @Override
    public String getEmailAddress() {
        return null;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    @Override
    public Locale getLocale() {
        return locale;
    }

    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    @Override
    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }

    @Override
    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "AuthenticatedUser{"
                + ", userName='" + userName + '\''
                + ", name='" + name + '\''
                + ", lastname='" + lastname + '\''
                + ", uid='" + uid + '\''
                + ", authorities=" + authorities
                + ", accountExpired=" + accountExpired
                + ", locale=" + locale
                + ", createdBy='" + createdBy + '\''
                + ", createdAt=" + createdAt
                + '}';
    }
}
