package com.biit.server.token;


import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.rest.exceptions.InvalidTemporalTokenException;
import com.biit.server.security.rest.exceptions.TemporalTokenDoesNotExistsException;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
public class TemporalTokenController {

    private final TemporalTokenProvider temporalTokenProvider;
    private final List<IAuthenticatedUserProvider> userServices;

    protected TemporalTokenController(TemporalTokenProvider temporalTokenProvider,
                                      List<IAuthenticatedUserProvider> userServices) {
        this.temporalTokenProvider = temporalTokenProvider;
        this.userServices = userServices;
    }

    public TemporalToken generateTemporalToken(UUID userUUID) {
        if (userUUID == null) {
            return null;
        }
        final IAuthenticatedUser user = userServices.get(0).findByUID(userUUID.toString()).orElseThrow(
                () -> new UserNotFoundException(this.getClass(), "No user found with UUID '" + userUUID + "'."));
        return generateTemporalToken(user);
    }


    public TemporalToken generateTemporalToken(IAuthenticatedUser user) {
        if (user == null) {
            return null;
        }
        return temporalTokenProvider.generateToken(user);
    }


    public TemporalToken findByContent(String content) {
        final TemporalToken temporalToken = temporalTokenProvider.findByContent(content).orElseThrow(
                () -> new TemporalTokenDoesNotExistsException(this.getClass(), "No token found"));
        if (temporalToken.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new InvalidTemporalTokenException(this.getClass(), "Token has expired.");
        }
        temporalTokenProvider.removeElement(temporalToken.getUserUUID());
        return temporalToken;
    }
}
