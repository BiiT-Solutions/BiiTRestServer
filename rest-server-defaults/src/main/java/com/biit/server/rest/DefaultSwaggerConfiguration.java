package com.biit.server.rest;

/*-
 * #%L
 * Rest Server Defaults
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;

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
    public OpenAPI myEntityOpenAPI() {
        return new OpenAPI()
                .info(new Info().title(getSwaggerTitle())
                        .description(getSwaggerDescription())
                        .version(getVersion() != null ? getVersion() : SWAGGER_DEFAULT_VERSION))
                .externalDocs(new ExternalDocumentation()
                        .description(getSwaggerTitle() + " Documentation")
                        .url(SWAGGER_URL));
    }

    protected String getVersion() {
        return this.getClass().getPackage().getImplementationVersion();
    }
}
