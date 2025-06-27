package com.biit.server.security.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;

public class AuthRequest {
    @NotBlank
    private String username;
    //Currently disabled. Waiting for confirmation.
    @JsonIgnore
    private String externalReference;
    @NotBlank
    private String password;

    public AuthRequest() {
        super();
    }

    public AuthRequest(String username, String password) {
        super();
        this.username = username;
        this.password = password;
    }

    public AuthRequest(String username, String externalReference, String password) {
        super();
        this.username = username;
        this.password = password;
        this.externalReference = externalReference;
    }


    public String getUsername() {
        if (username == null) {
            return null;
        }
        return username.trim();
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        if (password == null) {
            return null;
        }
        return password.trim();
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }
}
