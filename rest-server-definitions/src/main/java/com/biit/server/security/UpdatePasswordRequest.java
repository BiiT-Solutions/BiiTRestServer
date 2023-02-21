package com.biit.server.security;

public class UpdatePasswordRequest {
    private String oldPassword;

    private String newPassword;

    private String username;

    public UpdatePasswordRequest() {

    }

    public UpdatePasswordRequest(String oldPassword, String newPassword) {
        this();
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }

    public String getOldPassword() {
        return oldPassword.trim();
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword.trim();
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username.trim();
    }
}
