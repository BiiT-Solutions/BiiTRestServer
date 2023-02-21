package com.biit.server.security;

public class UpdatePasswordRequest {
    private String oldPassword;

    private String newPassword;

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
}
