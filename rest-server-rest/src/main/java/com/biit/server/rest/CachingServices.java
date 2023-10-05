package com.biit.server.rest;

import com.biit.server.controller.CacheController;
import com.biit.server.exceptions.NotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cache")
public class CachingServices {


    private final CacheController cacheController;

    public CachingServices(@Autowired(required = false) CacheController cacheController) {
        this.cacheController = cacheController;
    }

    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @Operation(summary = "Clears all cache areas from the server.", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping(value = "")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllCache(HttpServletResponse response, HttpServletRequest httpRequest) {
        if (cacheController != null) {
            cacheController.deleteAllCache();
        } else {
            throw new NotFoundException(this.getClass(),
                    "Bean 'CacheController' is not set! Do you have forgotten to include the bean on the @ComponentScan?'");
        }
    }
}
