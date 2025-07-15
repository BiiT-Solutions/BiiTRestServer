package com.biit.server.token;


import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.kafka.TemporalTokenEventSender;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.rest.exceptions.InvalidTemporalTokenException;
import com.biit.server.security.rest.exceptions.TemporalTokenDoesNotExistsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
public class TemporalTokenController {

    private final TemporalTokenProvider temporalTokenProvider;
    private final List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> userServices;

    private final TemporalTokenEventSender temporalTokenEventSender;


    protected TemporalTokenController(TemporalTokenProvider temporalTokenProvider,
                                      List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> userServices,
                                      @Autowired(required = false) TemporalTokenEventSender temporalTokenEventSender) {
        this.temporalTokenProvider = temporalTokenProvider;
        this.userServices = userServices;
        this.temporalTokenEventSender = temporalTokenEventSender;
    }


    public TemporalToken generateTemporalToken(UUID userUUID, String executedBy) {
        if (userUUID == null) {
            return null;
        }
        final IAuthenticatedUser user = userServices.get(0).findByUID(userUUID.toString()).orElseThrow(
                () -> new UserNotFoundException(this.getClass(), "No user found with UUID '" + userUUID + "'."));
        return generateTemporalToken(user, executedBy);
    }


    public TemporalToken generateTemporalToken(IAuthenticatedUser user, String executedBy) {
        if (user == null) {
            return null;
        }
        final TemporalToken temporalToken = temporalTokenProvider.generateToken(user);
        if (temporalTokenEventSender != null) {
            temporalTokenEventSender.sendToken(temporalToken, executedBy);
        }
        return temporalToken;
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


    public void addTemporalToken(TemporalToken temporalToken) {
        temporalTokenProvider.addTemporalToken(temporalToken);
    }
}
