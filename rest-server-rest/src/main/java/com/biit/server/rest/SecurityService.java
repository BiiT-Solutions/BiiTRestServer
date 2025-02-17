package com.biit.server.rest;


//@Service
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

    public String getTokenPrivilege() {
        return "TOKEN";
    }
}
