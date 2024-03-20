package com.biit.server.websockets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({"com.biit.usermanager", "com.biit.server", "com.biit.server.security", "com.biit.messagebird.client"})
@ConfigurationPropertiesScan({"com.biit.server.websockets", "com.biit.server.security.userguard"})
@EntityScan({"com.biit.server.persistence.entities", "com.biit.server.security.userguard"})
public class Server {

    public static void main(String[] args) {
        SpringApplication.run(Server.class, args);
    }
}
