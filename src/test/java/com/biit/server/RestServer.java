package com.biit.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Service;

@SpringBootApplication
@ComponentScan({"com.biit.server.security", "com.biit.messagebird"})
@ConfigurationPropertiesScan({"com.biit.server.security"})
@Service
public class RestServer {

    public static void main(String[] args) {
        SpringApplication.run(RestServer.class, args);
    }

}
