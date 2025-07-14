package com.biit.server.security.rest;

import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.token.TemporalToken;
import com.biit.server.token.TemporalTokenController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/temporal-tokens")
public class TemporalTokenServices {

    private final TemporalTokenController temporalTokenController;

    public TemporalTokenServices(TemporalTokenController temporalTokenController) {
        this.temporalTokenController = temporalTokenController;
    }


    @PreAuthorize("hasAnyAuthority(@securityService.tokenPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Creates a temporal token for a user.", description = "This token can be used for granting access to an application.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(value = "/users/{uuid}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public TemporalToken getTemporalToken(
            @Parameter(description = "UUID from an existing user", required = true) @PathVariable("uuid") UUID uuid, HttpServletRequest request,
            Authentication authentication) {
        return temporalTokenController.generateTemporalToken(uuid, authentication.getName());
    }


    @PreAuthorize("hasAnyAuthority(@securityService.tokenPrivilege, @securityService.adminPrivilege)")
    @Operation(summary = "Creates a temporal token for a user.", description = "This token can be used for granting access to an application.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
    public TemporalToken getTemporalToken(@RequestBody IAuthenticatedUser userDTO, HttpServletRequest request, Authentication authentication) {
        return temporalTokenController.generateTemporalToken(userDTO, authentication.getName());
    }
}
