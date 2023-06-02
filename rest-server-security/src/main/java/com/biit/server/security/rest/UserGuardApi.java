package com.biit.server.security.rest;

import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.JwtTokenUtil;
import com.biit.server.security.providers.UserGuardProvider;
import com.biit.server.security.userguard.UserGuardCode;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
//@ConditionalOnProperty("userguard.enabled")
@RequestMapping(value = "/auth/public", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
public class UserGuardApi {
    private final UserGuardProvider userGuardProvider;
    private final IAuthenticatedUserProvider authenticatedUserProvider;
    private final JwtTokenUtil jwtTokenUtil;

    private final NetworkController networkController;

    @Autowired
    public UserGuardApi(UserGuardProvider userGuardProvider, IAuthenticatedUserProvider authenticatedUserProvider,
                        JwtTokenUtil jwtTokenUtil, NetworkController networkController) {
        this.userGuardProvider = userGuardProvider;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.jwtTokenUtil = jwtTokenUtil;
        this.networkController = networkController;
    }


    @Operation(summary = "Generates a JWT Token from a valid user guard code.")
    @PostMapping(path = "/login/2fa/{userguard}")
    public ResponseEntity<IAuthenticatedUser> setUserGuard(@PathVariable(name = "userguard") String userguard,
                                                           HttpServletRequest httpRequest) {
        final String ip = networkController.getClientIP(httpRequest);
        final UserGuardCode guardCode = userGuardProvider.getUserGuard(userguard);
        if (guardCode != null) {
            final IAuthenticatedUser authenticatedUser = authenticatedUserProvider.findByUID(guardCode.getUserId()).orElseThrow(() ->
                    new UserNotFoundException(UserGuardApi.class, "Username not found with id '" + guardCode.getUserId() + "'.!"));
            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(authenticatedUser, ip))
                    .body(authenticatedUser);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
