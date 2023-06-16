package com.biit.server.rest;

import com.biit.server.controller.SimpleController;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.CreatedElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Very basic REST endpoints that not required a database access.
 *
 * @param <ENTITY>
 * @param <DTO>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 * @param <CONTROLLER>
 */
public abstract class SimpleServices<ENTITY, DTO extends CreatedElementDTO, PROVIDER, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>,
        CONTROLLER extends SimpleController<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER>> {

    private final CONTROLLER controller;

    protected SimpleServices(CONTROLLER controller) {
        this.controller = controller;
    }

    public CONTROLLER getController() {
        return controller;
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Creates an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public DTO add(@RequestBody DTO dto, Authentication authentication, HttpServletRequest request) {
        return getController().create(dto, authentication.getName());
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Creates a set of entities.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<DTO> add(@RequestBody Collection<DTO> dtos, Authentication authentication, HttpServletRequest request) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }
        return getController().create(dtos, authentication.getName());
    }
}
