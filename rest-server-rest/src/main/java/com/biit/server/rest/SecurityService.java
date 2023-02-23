package com.biit.server.rest;


import org.springframework.stereotype.Service;

@Service
public class SecurityService {

    public String getViewerPrivilege(){
        return "ROLE_VIEWER";
    }

    public String getAdminPrivilege(){
        return "ROLE_ADMIN";
    }

    public String getEditorPrivilege(){
        return "ROLE_EDITOR";
    }
}
