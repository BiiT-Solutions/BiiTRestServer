package com.biit.server.rest;

import com.biit.server.controller.ElementController;
import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.controllers.models.ElementDTO;
import com.biit.server.converters.models.ConverterRequest;
import com.biit.server.persistence.entities.Element;
import com.biit.server.persistence.repositories.ElementRepository;
import com.biit.server.providers.ElementProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Basic REST endpoints that includes the classical CRUD operations using a JpaRepository.
 *
 * @param <ENTITY>
 * @param <KEY>
 * @param <DTO>
 * @param <REPOSITORY>
 * @param <PROVIDER>
 * @param <CONVERTER_REQUEST>
 * @param <CONVERTER>
 * @param <CONTROLLER>
 */
public abstract class ElementServices<
        ENTITY extends Element<KEY>, KEY, DTO extends ElementDTO<KEY>,
        REPOSITORY extends ElementRepository<ENTITY, KEY>,
        PROVIDER extends ElementProvider<ENTITY, KEY, REPOSITORY>,
        CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>,
        CONTROLLER extends ElementController<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER>>
        extends CreatedElementServices<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER, CONTROLLER> {

    protected ElementServices(CONTROLLER controller) {
        super(controller);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Gets an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public DTO get(@Parameter(description = "Id of an existing application", required = true) @PathVariable("id") KEY id,
                   Authentication authentication, HttpServletRequest request) {
        final DTO dto = getController().get(id);
        canBeDoneForDifferentUsers(dto.getCreatedBy(), authentication);
        return dto;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Deletes an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public void delete(@Parameter(description = "Id of an existing application", required = true) @PathVariable("id") KEY id,
                       HttpServletRequest request) {
        getController().deleteById(id);
    }


}
