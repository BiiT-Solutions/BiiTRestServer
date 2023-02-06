package com.biit.server.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(value = "singleton")
public class ServerUrlConstructor {

    @Value("${security.server.url}")
    private String factServerUrl;

    public String getSecurityServerUrl() {
        return factServerUrl;
    }

    public String getJwt() {
        return "/auth/public/login";
    }
}
