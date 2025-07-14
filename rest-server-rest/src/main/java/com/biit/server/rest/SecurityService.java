package com.biit.server.rest;


import com.biit.server.rest.logger.RestLogger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.server.MethodNotAllowedException;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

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

    public String getOrganizationAdminPrivilege() {
        return "ORGANIZATION_ADMIN";
    }

    public void canBeDoneByDifferentUsers(Collection<String> userNames, Authentication authentication) {
        if (userNames != null && !userNames.isEmpty() && (userNames.size() > 1 || !Objects.equals(userNames.iterator().next(), authentication.getName()))) {
            final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            if (!grantedAuthorities.contains(getAdminPrivilege()) && !grantedAuthorities.contains(getEditorPrivilege())
                    && !grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
                RestLogger.warning(this.getClass(), "User '{}' cannot get information from '{}'.", authentication.getName(), userNames.iterator().next());
                throw new MethodNotAllowedException("You are not allowed to search information from other users.", null);
            }
        }
    }

    public void canBeDoneByDifferentUsers(String userName, Authentication authentication) {
        if (userName != null && !Objects.equals(userName, authentication.getName())) {
            final List<String> grantedAuthorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            if (!grantedAuthorities.contains(getAdminPrivilege()) && !grantedAuthorities.contains(getEditorPrivilege())
                    && !grantedAuthorities.contains(getOrganizationAdminPrivilege())) {
                RestLogger.warning(this.getClass(), "User '{}' cannot get information from '{}'.", authentication.getName(), userName);
                throw new MethodNotAllowedException("You are not allowed to search information from other users.", null);
            }
        }
    }
}
