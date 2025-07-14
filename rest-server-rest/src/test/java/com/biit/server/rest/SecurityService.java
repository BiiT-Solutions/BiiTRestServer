package com.biit.server.rest;

import org.springframework.stereotype.Service;

@Service
public class SecurityService {

    public String getViewerPrivilege() {
        return "VIEWER";
    }

    public String getAdminPrivilege() {
        return "ADMIN";
    }

    public String getEditorPrivilege() {
        return "EDITOR";
    }

    public String getOrganizationAdminPrivilege() {
        return "ORGANIZATION_ADMIN";
    }

    public String getTokenPrivilege() {
        return "TOKEN";
    }
}