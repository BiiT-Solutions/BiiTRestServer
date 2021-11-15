package com.biit.server.security.rest;

import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.JwtTokenUtil;
import com.biit.server.security.userguard.IGuardCode;
import com.biit.server.security.userguard.UserGuardManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
//@ConditionalOnProperty("userguard.enabled")
@RequestMapping(value = "api/public", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
public class UserGuardApi {
    private final UserGuardManager userGuardManager;
    private final IAuthenticatedUserProvider authenticatedUserProvider;
    private final JwtTokenUtil jwtTokenUtil;

    @Autowired
    public UserGuardApi(UserGuardManager userGuardManager, IAuthenticatedUserProvider authenticatedUserProvider, JwtTokenUtil jwtTokenUtil) {
        this.userGuardManager = userGuardManager;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.jwtTokenUtil = jwtTokenUtil;
    }


    @PostMapping(path = "login/2fa/{userguard}")
    public ResponseEntity<IAuthenticatedUser> setUserGuard(@PathVariable(name = "userguard") String userguard,
                                                           HttpServletRequest httpRequest) {
        final IGuardCode guardCode = userGuardManager.getUserGuard(userguard);
        if (guardCode != null) {
            final IAuthenticatedUser authenticatedUser = authenticatedUserProvider.findByUniqueId(guardCode.getUserId()).orElseThrow(() ->
                    new UserNotFoundException(UserGuardApi.class, "Username not found with id '" + guardCode.getUserId() + "'.!"));
            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(authenticatedUser))
                    .body(authenticatedUser);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
