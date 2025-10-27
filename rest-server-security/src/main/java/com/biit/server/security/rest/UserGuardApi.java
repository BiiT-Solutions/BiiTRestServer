package com.biit.server.security.rest;

/*-
 * #%L
 * Rest Server Security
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

import com.biit.logger.mail.exceptions.EmailNotSentException;
import com.biit.server.email.ServerEmailService;
import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.logger.RestServerLogger;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.JwtTokenUtil;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.providers.UserGuardProvider;
import com.biit.server.security.userguard.UserGuardCode;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@ConditionalOnProperty("userguard.enabled")
@RequestMapping(value = "/auth/public", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
public class UserGuardApi {
    private final UserGuardProvider userGuardProvider;
    private final List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> authenticatedUserProviders;
    private final JwtTokenUtil jwtTokenUtil;

    private final NetworkController networkController;

    private final ServerEmailService serverEmailService;

    @Autowired
    public UserGuardApi(@Autowired(required = false) UserGuardProvider userGuardProvider,
                        List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> authenticatedUserProviders,
                        JwtTokenUtil jwtTokenUtil, NetworkController networkController, ServerEmailService serverEmailService) {
        this.userGuardProvider = userGuardProvider;
        this.authenticatedUserProviders = authenticatedUserProviders;
        this.jwtTokenUtil = jwtTokenUtil;
        this.networkController = networkController;
        this.serverEmailService = serverEmailService;
    }


    @Operation(summary = "Generates a JWT Token from a valid user guard code.")
    @PostMapping(path = "/login/2fa/{userguard}")
    public ResponseEntity<IAuthenticatedUser> setUserGuard(@PathVariable(name = "userguard") String userguard,
                                                           HttpServletRequest httpRequest) {
        final String ip = networkController.getClientIP(httpRequest);
        final UserGuardCode guardCode = userGuardProvider.getUserGuard(userguard);
        if (guardCode != null) {
            // Get user identity and set it on the spring security context
            IAuthenticatedUser authenticatedUser = null;

            for (IAuthenticatedUserProvider<? extends IAuthenticatedUser> authenticatedUserProvider : authenticatedUserProviders) {
                authenticatedUser = authenticatedUserProvider.findByUID(guardCode.getUserId()).orElse(null);
                if (authenticatedUser != null) {
                    break;
                }
            }
            if (authenticatedUser == null) {
                throw new UserNotFoundException(UserGuardApi.class, "Username not found with id '" + guardCode.getUserId() + "'.!");
            }
            try {
                return ResponseEntity.ok()
                        .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(authenticatedUser, ip))
                        .body(authenticatedUser);
            } finally {
                try {
                    serverEmailService.sendAccessAccount(authenticatedUser.getEmailAddress(), ip);
                } catch (EmailNotSentException e) {
                    RestServerLogger.severe(this.getClass(), e.getMessage());
                } catch (Exception e) {
                    RestServerLogger.errorMessage(this.getClass(), e);
                }
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
