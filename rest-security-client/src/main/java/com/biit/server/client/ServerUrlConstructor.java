package com.biit.server.client;

import org.springframework.stereotype.Component;

@Component
public class ServerUrlConstructor {

    public String getJwt() {
        return "/auth/public/login";
    }
}
