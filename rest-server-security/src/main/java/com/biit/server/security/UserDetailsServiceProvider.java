package com.biit.server.security;

/*-
 * #%L
 * Rest Server Security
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


import com.biit.server.logger.JwtFilterLogger;
import com.biit.server.security.model.IAuthenticatedUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/**
 * Is automatically injected to the AuthenticationManager in WebSecurityConfig
 */
@Component
public class UserDetailsServiceProvider implements UserDetailsService {

    private final List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> authenticatedUserProviders;

    public UserDetailsServiceProvider(List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> authenticatedUserProviders) {
        this.authenticatedUserProviders = authenticatedUserProviders;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Get user identity and set it on the spring security context
        IAuthenticatedUser authenticatedUser = null;

        for (IAuthenticatedUserProvider<? extends IAuthenticatedUser> authenticatedUserProvider : authenticatedUserProviders) {
            authenticatedUser = authenticatedUserProvider.findByUsername(username).orElse(null);
            if (authenticatedUser != null) {
                break;
            }
        }

        if (authenticatedUser == null) {
            throw new UsernameNotFoundException(String.format("User '%s' not found!", username));
        }

        JwtFilterLogger.debug(this.getClass(), "User '" + username + "' has been found for authorization");

        //Get the password.
        String password = null;
        for (IAuthenticatedUserProvider<? extends IAuthenticatedUser> authenticatedUserProvider : authenticatedUserProviders) {
            try {
                password = authenticatedUserProvider.getPasswordByUid(authenticatedUser.getUID());
                if (password != null) {
                    break;
                }
            } catch (Exception ignored) {
                //Try next provider...
            }
        }

        JwtFilterLogger.debug(this.getClass(), "Password '" + password + "' has been found for authorization");

        final IAuthenticatedUser finalAuthenticatedUser = authenticatedUser;
        final String finalPassword = password;
        return new UserDetails() {
            @Serial
            private static final long serialVersionUID = 4871500269554832006L;

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return finalAuthenticatedUser.getAuthorities();
            }

            @Override
            public String getPassword() {
                return finalPassword;
            }

            @Override
            public String getUsername() {
                return finalAuthenticatedUser.getUsername();
            }

            @Override
            public boolean isAccountNonExpired() {
                return finalAuthenticatedUser.isAccountNonExpired();
            }

            @Override
            public boolean isAccountNonLocked() {
                return finalAuthenticatedUser.isAccountNonLocked();
            }

            @Override
            public boolean isCredentialsNonExpired() {
                return finalAuthenticatedUser.isCredentialsNonExpired();
            }

            @Override
            public boolean isEnabled() {
                return finalAuthenticatedUser.isEnabled();
            }

        };
    }
}
