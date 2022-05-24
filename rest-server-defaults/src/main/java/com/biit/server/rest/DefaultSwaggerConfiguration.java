package com.biit.server.rest;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public abstract class DefaultSwaggerConfiguration {
    private static final String SWAGGER_URL = "https://biit-solutions.com/";
    private static final String SWAGGER_DEFAULT_VERSION = "Dev";

    public abstract String getSwaggerTitle();

    public abstract String getSwaggerDescription();

    public abstract String getSwaggerGroup();

    public abstract String[] getPackagesToScan();

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group(getSwaggerGroup())
                .packagesToScan(getPackagesToScan())
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public OpenAPI userManagerSystemOpenAPI() {
        return new OpenAPI()
                .info(new Info().title(getSwaggerTitle())
                        .description(getSwaggerDescription())
                        .version(DefaultSwaggerConfiguration.class.getPackage().getImplementationVersion() != null ?
                                DefaultSwaggerConfiguration.class.getPackage().getImplementationVersion() : SWAGGER_DEFAULT_VERSION))
                .externalDocs(new ExternalDocumentation()
                        .description(getSwaggerTitle() + " Documentation")
                        .url(SWAGGER_URL));
    }
}
