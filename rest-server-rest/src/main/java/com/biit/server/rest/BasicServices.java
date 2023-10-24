package com.biit.server.rest;

import com.biit.server.controller.BasicElementController;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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
public abstract class BasicServices<ENTITY extends Element<KEY>, KEY, DTO extends ElementDTO<KEY>, REPOSITORY extends ElementRepository<ENTITY, KEY>,
        PROVIDER extends ElementProvider<ENTITY, KEY, REPOSITORY>, CONVERTER_REQUEST extends ConverterRequest<ENTITY>,
        CONVERTER extends ElementConverter<ENTITY, DTO, CONVERTER_REQUEST>,
        CONTROLLER extends BasicElementController<ENTITY, KEY, DTO, REPOSITORY, PROVIDER, CONVERTER_REQUEST, CONVERTER>>
        extends CreatedElementServices<ENTITY, DTO, PROVIDER, CONVERTER_REQUEST, CONVERTER, CONTROLLER> {

    protected BasicServices(CONTROLLER controller) {
        super(controller);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Gets all", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAll(HttpServletRequest request) {
        return getController().get();
    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Gets all created by the currently authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/user", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAllCreatedByYourself(Authentication authentication, HttpServletRequest request) {
        return getController().getByCreatedBy(authentication.getName());
    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Counts all created by the currently authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/user/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public long countAllByYourself(Authentication authentication, HttpServletRequest request) {
        return getController().countByCreatedBy(authentication.getName());
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Gets all created by the selected user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/user/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> getAllCreatedBy(
            @Parameter(description = "The elements created by this user ", required = true) @PathVariable("username") String username,
            HttpServletRequest request) {
        return getController().getByCreatedBy(username);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Counts all created by the selected user.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/user/{username}/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public long countAllByCreatedBy(@Parameter(description = "The elements created by this user ", required = true) @PathVariable("username") String username,
                                    HttpServletRequest request) {
        return getController().countByCreatedBy(username);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.viewerPrivilege, @securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Counts all entities.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public long count(HttpServletRequest request) {
        return getController().count();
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
    @Operation(summary = "Creates a set of entities.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DTO> add(@RequestBody Collection<DTO> dtos, Authentication authentication, HttpServletRequest request) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }
        return getController().create(dtos, authentication.getName());
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Deletes an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public void delete(@Parameter(description = "Id of an existing application", required = true) @PathVariable("id") KEY id,
                       HttpServletRequest request) {
        getController().deleteById(id);
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Deletes an entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping(value = "/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public void delete(@RequestBody DTO dto, Authentication authentication, HttpServletRequest request) {
        getController().delete(dto, authentication.getName());
    }

    @PreAuthorize("hasAnyAuthority(@securityService.editorPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Updates a entity.", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public DTO update(@RequestBody DTO dto, Authentication authentication, HttpServletRequest request) {
        return getController().update(dto, authentication.getName());
    }
}
