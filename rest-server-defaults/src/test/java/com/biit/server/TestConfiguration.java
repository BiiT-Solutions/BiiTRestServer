package com.biit.server;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestPropertySource;

@Configuration
@ComponentScan({"com.biit.server.security", "com.biit.server.rest", "com.biit.messagebird"})
@TestPropertySource("classpath:application.properties")
public class TestConfiguration {

}
