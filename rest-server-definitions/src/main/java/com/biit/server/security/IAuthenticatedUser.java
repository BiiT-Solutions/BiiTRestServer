package com.biit.server.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public interface IAuthenticatedUser extends UserDetails {
    // private final static Collection<? extends GrantedAuthority> ROLES = Collections.singleton(new SimpleGrantedAuthority("ROLE_USER"));
    Collection<? extends GrantedAuthority> getAuthorities();

    String getUID();

    String getUsername();

    String getFullName();

    String getMobilePhone();

    String getEmailAddress();

    void setPassword(String newPassword);

    String getName();

    String getLastname();
}
