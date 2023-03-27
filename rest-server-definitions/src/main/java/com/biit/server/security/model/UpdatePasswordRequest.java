package com.biit.server.security.model;

public class UpdatePasswordRequest {
    private String oldPassword;

    private String newPassword;

    public UpdatePasswordRequest() {

    }

    public UpdatePasswordRequest(String oldPassword, String newPassword) {
        this();
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }

    public String getOldPassword() {
        if (oldPassword != null) {
            return oldPassword.trim();
        }
        return null;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        if (newPassword != null) {
            return newPassword.trim();
        }
        return null;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
