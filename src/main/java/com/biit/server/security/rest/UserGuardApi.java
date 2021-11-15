package com.biit.server.security.rest;

import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.JwtTokenUtil;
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
    private final JwtTokenUtil jwtTokenUtil;

    @Autowired
    public UserGuardApi(UserGuardManager userGuardManager, JwtTokenUtil jwtTokenUtil) {
        this.userGuardManager = userGuardManager;
        this.jwtTokenUtil = jwtTokenUtil;
    }


    @PostMapping(path = "login/2fa/{userguard}")
    public ResponseEntity<IAuthenticatedUser> setUserGuard(@PathVariable(name = "userguard") String userguard,
                                                           HttpServletRequest httpRequest) {
        final IAuthenticatedUser user = userGuardManager.getAuthenticatedUser(userguard);
        if (user != null) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(user))
                    .body(user);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
