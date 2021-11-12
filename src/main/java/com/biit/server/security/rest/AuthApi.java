package com.biit.server.security.rest;

import com.biit.messagebird.client.MessageBirdClient;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.JwtTokenUtil;
import com.biit.server.security.rest.dto.AuthRequest;
import com.biit.server.security.rest.dto.CreateUserRequest;
import com.biit.server.security.userguard.UserGuardManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(value = "api/public", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
public class AuthApi {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final IAuthenticatedUserProvider userService;
    private final UserGuardManager userGuardManager;
    private final MessageBirdClient messageBirdClient;
    private final boolean userGuardEnabled;
    private final String userGuardMessage;

    @Autowired
    public AuthApi(AuthenticationManager authenticationManager, JwtTokenUtil jwtTokenUtil, IAuthenticatedUserProvider userService,
                   UserGuardManager userGuardManager, MessageBirdClient messageBirdClient,
                   @Value("${userguard.enabled}") String userGuardEnabledProperty,
                   @Value("${userguard.message}") String userGuardMessage) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userService = userService;
        this.userGuardManager = userGuardManager;
        this.messageBirdClient = messageBirdClient;
        this.userGuardMessage = userGuardMessage;

        boolean defineduserGuardEnabled;
        if (userGuardEnabledProperty == null) {
            defineduserGuardEnabled = false;
        } else {
            defineduserGuardEnabled = Boolean.parseBoolean(userGuardEnabledProperty);
        }
        userGuardEnabled = defineduserGuardEnabled;
    }


    @PostMapping(path = "login")
    public ResponseEntity<IAuthenticatedUser> login(@RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        try {
            //We verify the provided credentials using the authentication manager
            final Authentication authenticate = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            final IAuthenticatedUser user = (IAuthenticatedUser) authenticate.getPrincipal();

            //We generate the JWT token and return it as a response header along with the user identity information in the response body.
            if (userGuardEnabled) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(user))
                        .body(user);
            } else {
                //If User Guard is enabled, authorization token only sent after completing the 2FA.
                userGuardManager.getGuardCode(user);
                messageBirdClient.sendSmsMessage(user.getMobilePhone(), userGuardMessage);
                return ResponseEntity.ok()
                        .body(user);
            }
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping(path = "login/2fa/${userguard}")
    public ResponseEntity<IAuthenticatedUser> login(
            @PathVariable(name = "userguard") String userguard,
            HttpServletRequest httpRequest) {
        userGuardManager.getGuardCode(authenticatedUser2.getUniqueId());
    }

    @PostMapping(path = "register")
    public IAuthenticatedUser register(@RequestBody CreateUserRequest request) {
        return userService.create(request);
    }


}
