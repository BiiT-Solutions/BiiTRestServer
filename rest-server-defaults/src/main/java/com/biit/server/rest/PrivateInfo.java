package com.biit.server.rest;

import com.biit.server.logger.RestServerLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.AbstractEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/properties")
public class PrivateInfo {

    private final Environment environment;

    @Autowired
    public PrivateInfo(Environment environment) {
        this.environment = environment;
    }

    @Operation(summary = "Gets all environmental properties.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Map<Object, Object> getAllProperties(HttpServletRequest httpRequest) {
        final Properties props = new Properties();
        final MutablePropertySources propertySources = ((AbstractEnvironment) environment).getPropertySources();
        StreamSupport.stream(propertySources.spliterator(), false)
                .filter(EnumerablePropertySource.class::isInstance)
                .map(ps -> ((EnumerablePropertySource<?>) ps).getPropertyNames())
                .flatMap(Arrays::stream)
                .forEach(propName -> props.setProperty(propName, environment.getProperty(propName)));

        return sortProperties(props);
    }

    private Map<Object, Object> sortProperties(Properties properties) {
        try {
            return new TreeMap<>(properties);
        } catch (Exception e) {
            RestServerLogger.errorMessage(this.getClass(), e);
        }
        return Collections.emptyMap();
    }
}

