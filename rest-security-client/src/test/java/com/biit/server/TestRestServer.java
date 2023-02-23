package com.biit.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@SpringBootApplication
@Service
public class TestRestServer {

    public static void main(String[] args) {
        SpringApplication.run(TestRestServer.class, args);
    }

}
