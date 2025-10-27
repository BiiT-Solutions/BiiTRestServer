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
import com.biit.messagebird.client.MessageBirdClient;
import com.biit.messagebird.exceptions.InvalidSmsReceiverException;
import com.biit.messagebird.exceptions.MessageTooLongException;
import com.biit.rest.exceptions.EmptyResultException;
import com.biit.server.email.ServerEmailService;
import com.biit.server.exceptions.InvalidRequestException;
import com.biit.server.exceptions.UserExpiredException;
import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.logger.RestServerLogger;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.JwtTokenUtil;
import com.biit.server.security.model.AuthRequest;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.model.UpdatePasswordRequest;
import com.biit.server.security.providers.UserGuardProvider;
import com.biit.server.security.rest.exceptions.InvalidTemporalTokenException;
import com.biit.server.security.rest.exceptions.TemporalTokenDoesNotExistsException;
import com.biit.server.token.TemporalToken;
import com.biit.server.token.TemporalTokenController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.InternalServerErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping(value = "/auth")
public class AuthApi {
    private static final int MAX_WAITING_SECONDS = 10;
    private static final long MILLIS = 1000L;

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> userServices;
    private final UserGuardProvider userGuardProvider;
    private final MessageBirdClient messageBirdClient;
    private final boolean userGuardEnabled;
    private final String userGuardMessage;
    private final BruteForceService bruteForceService;

    private final NetworkController networkController;

    private final SecureRandom random = new SecureRandom();

    @Value("${bcrypt.salt:}")
    private String bcryptSalt;

    private final ServerEmailService serverEmailService;

    private final TemporalTokenController temporalTokenController;

    @Autowired
    public AuthApi(AuthenticationManager authenticationManager, JwtTokenUtil jwtTokenUtil,
                   List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> userServices,
                   @Autowired(required = false) UserGuardProvider userGuardProvider, MessageBirdClient messageBirdClient,
                   @Value("${userguard.enabled:false}") String userGuardEnabledProperty,
                   @Value("${userguard.message:}") String userGuardMessage, BruteForceService bruteForceService,
                   NetworkController networkController, ServerEmailService serverEmailService,
                   TemporalTokenController temporalTokenController) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userServices = userServices;
        this.userGuardProvider = userGuardProvider;
        this.messageBirdClient = messageBirdClient;
        this.userGuardMessage = userGuardMessage;
        this.bruteForceService = bruteForceService;
        this.networkController = networkController;
        this.serverEmailService = serverEmailService;
        this.temporalTokenController = temporalTokenController;

        final boolean definedUserGuardEnabled;
        if (userGuardEnabledProperty == null) {
            definedUserGuardEnabled = false;
        } else {
            definedUserGuardEnabled = Boolean.parseBoolean(userGuardEnabledProperty);
        }
        userGuardEnabled = definedUserGuardEnabled;
    }


    @Operation(summary = "Logins into the system and generates a JWT Token (if userguard is disabled)")
    @PostMapping(path = "/public/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IAuthenticatedUser> login(@RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        final String ip = networkController.getClientIP(httpRequest);
        try {
            //Check if the IP is blocked.
            if (bruteForceService.isBlocked(ip)) {
                try {
                    Thread.sleep(random.nextInt(MAX_WAITING_SECONDS) * MILLIS);
                    RestServerLogger.warning(this.getClass(), "Too many attempts from IP '" + ip + "'.");
                    final HttpHeaders headers = new HttpHeaders();
                    headers.add(HttpHeaders.RETRY_AFTER, String.valueOf(bruteForceService.getElementsTime().get(ip)
                            + bruteForceService.getExpirationTime()));
                    return new ResponseEntity<>(headers, HttpStatus.LOCKED);
                } catch (InterruptedException e) {
                    try {
                        RestServerLogger.warning(this.getClass(), "Too many attempts from IP '" + ip + "'.");
                        final HttpHeaders headers = new HttpHeaders();
                        headers.add(HttpHeaders.RETRY_AFTER, String.valueOf(bruteForceService.getElementsTime().get(ip)
                                + bruteForceService.getExpirationTime()));
                        return new ResponseEntity<>(headers, HttpStatus.LOCKED);
                    } finally {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            //We verify the provided credentials using the authentication manager
            RestServerLogger.debug(this.getClass(), "Trying to log in with '" + request.getUsername() + "' with salt '"
                    + bcryptSalt + "'.");

            try {
                try {
                    final IAuthenticatedUser user;
                    if (userServices.isEmpty()) {
                        throw new InternalServerErrorException("User connector is not ready!");
                    }
                    if (request.getUsername() != null) {
                        user = userServices.get(0).findByUsername(request.getUsername()).orElseThrow(() ->
                                new UsernameNotFoundException(String.format("User '%s' not found!", request.getUsername())));
                    } else if (request.getExternalReference() != null) {
                        user = userServices.get(0).findByExternalReference(request.getExternalReference()).orElseThrow(() ->
                                new UsernameNotFoundException(String.format("User '%s' not found!", request.getUsername())));
                    } else {
                        throw new InvalidRequestException(this.getClass(), "No user data provided!");
                    }

                    //The Account has expired.
                    if (user.getAccountExpirationTime() != null && LocalDateTime.now().isAfter(user.getAccountExpirationTime())) {
                        throw new UserExpiredException(this.getClass(), "User account has expired!");
                    }

                    final Authentication authenticate = authenticationManager
                            .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), bcryptSalt + request.getPassword()));
                    RestServerLogger.debug(this.getClass(), "User '" + request.getUsername() + "' authenticated.");

                    bruteForceService.loginSucceeded(ip);
                    RestServerLogger.debug(this.getClass(), "User '" + authenticate.getName() + "' found!.");

                    //We generate the JWT token and return it as a response header along with the user identity information in the response body.
                    if (!userGuardEnabled || userGuardProvider == null) {
                        try {
                            return ResponseEntity.ok()
                                    .header(HttpHeaders.EXPIRES, String.valueOf(jwtTokenUtil.getJwtExpirationTime()))
                                    .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(user, ip)).body(user);
                        } finally {
                            try {
                                serverEmailService.sendAccessAccount(user.getEmailAddress(), ip);
                            } catch (EmailNotSentException e) {
                                RestServerLogger.severe(this.getClass(), e.getMessage());
                            } catch (Exception e) {
                                RestServerLogger.errorMessage(this.getClass(), e);
                            }
                        }
                    } else {
                        //If User Guard is enabled, authorization token only sent after completing the 2FA.
                        try {
                            messageBirdClient.sendSmsMessage(user.getMobilePhone(), String.format(userGuardMessage,
                                    userGuardProvider.getGuardCodeByUser(user).getUserCode()));
                            return ResponseEntity.accepted()
                                    .body(user);
                        } catch (MessageTooLongException | InvalidSmsReceiverException | EmptyResultException
                                 | NullPointerException e) {
                            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
                        }
                    }
                } catch (UsernameNotFoundException e) {
                    RestServerLogger.warning(this.getClass(), "User '"
                            + (request.getUsername() != null ? request.getUsername() : request.getExternalReference())
                            + "' does not exist!.");
                    throw new BadCredentialsException("Invalid credentials!");
                }
            } catch (AccountExpiredException e) {
                throw new UserExpiredException(this.getClass(), "User account '" + request.getUsername() + "' has expired!", e);
            }
        } catch (BadCredentialsException ex) {
            RestServerLogger.warning(this.getClass(), "Invalid credentials set from ip '" + ip + "' for '" + request.getUsername() + "'!");

            //Create a default user if no user exists. Needed when the database is encrypted.
            if (!userServices.isEmpty() && userServices.get(0).count() == 0) {
                RestServerLogger.info(this.getClass(), "Creating default user '" + request.getUsername() + "'.");
                final IAuthenticatedUser user = userServices.get(0).create(
                        new CreateUserRequest(request.getUsername(), request.getPassword(), "ROLE_ADMIN"), null);
                final long jwtExpiration = jwtTokenUtil.getJwtExpirationTime();
                final String jwtToken = jwtTokenUtil.generateAccessToken(user, ip);
                user.setPassword(jwtToken);
                final HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.EXPIRES, String.valueOf(jwtExpiration));
                headers.add(HttpHeaders.AUTHORIZATION, jwtToken);
                return new ResponseEntity<>(user, headers, HttpStatus.CREATED);
            } else if (userServices.isEmpty()) {
                throw new RuntimeException("No user service defined. Are you importing the bean correctly?");
            }
            bruteForceService.loginFailed(ip);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }


    @Operation(summary = "Authenticate user by token.", description = "Creates a jwt token for a participant")
    @GetMapping(value = "/public/login/tokens/{tokenValue}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IAuthenticatedUser> authenticateUser(
            @Parameter(description = "Token", required = true)
            @PathVariable("tokenValue") String tokenValue, HttpServletRequest httpRequest) {
        final String ip = networkController.getClientIP(httpRequest);
        try {
            //Check if the IP is blocked.
            if (bruteForceService.isBlocked(ip)) {
                try {
                    Thread.sleep(random.nextInt(MAX_WAITING_SECONDS) * MILLIS);
                    RestServerLogger.warning(this.getClass(), "Too many attempts from IP '" + ip + "'.");
                    final HttpHeaders headers = new HttpHeaders();
                    headers.add(HttpHeaders.RETRY_AFTER, String.valueOf(bruteForceService.getElementsTime().get(ip)
                            + bruteForceService.getExpirationTime()));
                    return new ResponseEntity<>(headers, HttpStatus.LOCKED);
                } catch (InterruptedException e) {
                    try {
                        RestServerLogger.warning(this.getClass(), "Too many attempts from IP '" + ip + "'.");
                        final HttpHeaders headers = new HttpHeaders();
                        headers.add(HttpHeaders.RETRY_AFTER, String.valueOf(bruteForceService.getElementsTime().get(ip)
                                + bruteForceService.getExpirationTime()));
                        return new ResponseEntity<>(headers, HttpStatus.LOCKED);
                    } finally {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            final TemporalToken token = temporalTokenController.findByContent(tokenValue);

            final IAuthenticatedUser user = userServices.get(0).findByUID(token.getUserUUID()).orElseThrow(
                    () -> new UserNotFoundException(this.getClass(), "No user found with UUID '" + token.getUserUUID() + "'."));

            bruteForceService.loginSucceeded(ip);

            return ResponseEntity.ok()
                    .header(HttpHeaders.EXPIRES, String.valueOf(jwtTokenUtil.getJwtExpirationTime()))
                    .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(user, ip)).body(user);
        } catch (TemporalTokenDoesNotExistsException | InvalidTemporalTokenException e) {
            RestServerLogger.warning(this.getClass(), "Invalid token '" + tokenValue + "' set from ip '" + ip + "'!");
            bruteForceService.loginFailed(ip);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }


    @PreAuthorize("hasAuthority(@securityService.adminPrivilege)")
    @Operation(summary = "Adds a new user into the system", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(path = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public IAuthenticatedUser register(@RequestBody CreateUserRequest request, Authentication authentication) {
        return userServices.get(0).create(request, authentication.getName());
    }


    @PreAuthorize("hasAuthority(@securityService.adminPrivilege)")
    @Operation(summary = "Updates a user.", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping(path = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public IAuthenticatedUser update(@RequestBody CreateUserRequest request, Authentication authentication) {
        return userServices.get(0).updateUser(request, authentication.getName());
    }


    @PreAuthorize("hasAuthority(@securityService.viewerPrivilege)")
    @Operation(summary = "Gets all users.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(path = "/register", produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<? extends IAuthenticatedUser> getAll(HttpServletRequest httpRequest) {
        return userServices.get(0).findAll();
    }


    @PreAuthorize("hasAuthority(@securityService.adminPrivilege)")
    @Operation(summary = "Deletes a user.", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping(path = "/register/{username}")
    public void delete(@Parameter(description = "Username of an existing user", required = true) @PathVariable("username") String username,
                       Authentication authentication, HttpServletRequest httpRequest) {
        if (Objects.equals(authentication.getName(), username)) {
            throw new InvalidRequestException(this.getClass(), "You cannot delete the current user!");
        }
        userServices.get(0).deleteUser(authentication.getName(), username);
    }


    @PreAuthorize("hasAuthority(@securityService.adminPrivilege)")
    @Operation(summary = "Deletes a user.", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping(path = "/register/references/{externalReference}")
    public void deleteByExternalReference(@Parameter(description = "Reference from a 3rd party application", required = true)
                                          @PathVariable("externalReference") String externalReference, Authentication authentication,
                                          HttpServletRequest httpRequest) {
        final Optional<? extends IAuthenticatedUser> user = userServices.get(0).findByExternalReference(externalReference);
        if (user.isEmpty()) {
            throw new UserNotFoundException(this.getClass(), "User not found with reference '" + externalReference + "'!");
        }
        if (Objects.equals(authentication.getName(), user.get().getUsername())) {
            throw new InvalidRequestException(this.getClass(), "You cannot delete the current user!");
        }
        userServices.get(0).delete(user.get());
    }


    @PreAuthorize("hasAuthority(@securityService.viewerPrivilege)")
    @Operation(summary = "Updates a password.", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(path = "/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(value = HttpStatus.ACCEPTED)
    public void updatePassword(@RequestBody UpdatePasswordRequest request, Authentication authentication, HttpServletRequest httpRequest)
            throws InterruptedException {
        Thread.sleep(random.nextInt(MAX_WAITING_SECONDS) * MILLIS);
        userServices.get(0).updatePassword(authentication.getName(), request.getOldPassword(), request.getNewPassword(), authentication.getName());
    }


    @PreAuthorize("hasAuthority(@securityService.viewerPrivilege)")
    @Operation(summary = "Get roles.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(path = "/roles", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(value = HttpStatus.ACCEPTED)
    public Set<String> getRoles(Authentication authentication, HttpServletRequest httpRequest) {
        return userServices.get(0).getRoles(authentication.getName(), null);
    }


    @PreAuthorize("hasAuthority(@securityService.viewerPrivilege)")
    @Operation(summary = "Renew JWT Token.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping(path = "/jwt/renew", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(value = HttpStatus.ACCEPTED)
    public ResponseEntity<String> getNewJWT(Authentication authentication, HttpServletRequest httpRequest) {
        final IAuthenticatedUser user = userServices.get(0).findByUsername(authentication.getName()).orElseThrow(() ->
                new UsernameNotFoundException(String.format("User '%s' not found!", authentication.getName())));
        final String ip = networkController.getClientIP(httpRequest);
        final long jwtExpiration = jwtTokenUtil.getJwtExpirationTime();
        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, jwtTokenUtil.generateAccessToken(user, ip))
                .header(HttpHeaders.EXPIRES, String.valueOf(jwtExpiration))
                .build();
    }

}
