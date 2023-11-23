package com.biit.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Service;

@SpringBootApplication
@ConfigurationPropertiesScan({"com.biit.server"})
@ComponentScan({"com.biit.server", "com.biit.kafka"})
public class TestRestServer {

    public static void main(String[] args) {
        SpringApplication.run(TestRestServer.class, args);
    }

}
