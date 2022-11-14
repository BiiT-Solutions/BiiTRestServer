package com.biit.server.security;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CreateUserRequest {
    private String uniqueId;
    private String username;
    private String name;
    private String lastname;
    private String password;
    private Set<String> authorities;

    public CreateUserRequest() {

    }

    public CreateUserRequest(String username, String password, String... authorities) {
        this();
        setName("");
        setLastname("");
        setUsername(username);
        setPassword(password);
        final Set<String> authoritiesAsSet = new HashSet<>();
        Collections.addAll(authoritiesAsSet, authorities);
        setAuthorities(authoritiesAsSet);
    }

    public String getUsername() {
        return username;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastname() {
        return lastname;
    }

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
}
