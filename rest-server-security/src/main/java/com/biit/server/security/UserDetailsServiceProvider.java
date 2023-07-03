package com.biit.server.security;


import com.biit.server.logger.JwtFilterLogger;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * Is automatically injected to the AuthenticationManager in WebSecurityConfig
 */
@Component
public class UserDetailsServiceProvider implements UserDetailsService {

    private final IAuthenticatedUserProvider authenticatedUserProvider;

    public UserDetailsServiceProvider(IAuthenticatedUserProvider authenticatedUserProvider) {
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final IAuthenticatedUser authenticatedUser = authenticatedUserProvider.findByUsername(username).orElseThrow(() ->
                new UsernameNotFoundException(String.format("User '%s' not found!", username)));
        JwtFilterLogger.debug(this.getClass().getName(), "User '" + username + "' has been found for authorization");

        //Get the password.
        final String password = authenticatedUserProvider.getPasswordByUid(authenticatedUser.getUID());
        JwtFilterLogger.debug(this.getClass().getName(), "Password '" + password + "' has been found for authorization");

        return new UserDetails() {
            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return authenticatedUser.getAuthorities();
            }

            @Override
            public String getPassword() {
                return password;
            }

            @Override
            public String getUsername() {
                return authenticatedUser.getUsername();
            }

            @Override
            public boolean isAccountNonExpired() {
                return authenticatedUser.isAccountNonExpired();
            }

            @Override
            public boolean isAccountNonLocked() {
                return authenticatedUser.isAccountNonLocked();
            }

            @Override
            public boolean isCredentialsNonExpired() {
                return authenticatedUser.isCredentialsNonExpired();
            }

            @Override
            public boolean isEnabled() {
                return authenticatedUser.isEnabled();
            }

        };
    }
}
