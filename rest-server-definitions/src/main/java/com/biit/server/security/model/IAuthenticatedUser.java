package com.biit.server.security.model;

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
