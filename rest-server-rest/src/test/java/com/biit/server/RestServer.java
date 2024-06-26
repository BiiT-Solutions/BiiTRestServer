package com.biit.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ConfigurationPropertiesScan({"com.biit.server"})
@ComponentScan({"com.biit.server", "com.biit.messagebird.client", "com.biit.usermanager.client"})
public class RestServer {

    public static void main(String[] args) {
        SpringApplication.run(RestServer.class, args);
    }

}
