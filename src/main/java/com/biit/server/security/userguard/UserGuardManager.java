package com.biit.server.security.userguard;

import com.biit.messagebird.exceptions.SmsAlreadySentException;
import com.biit.server.logger.RestServerLogger;
import com.biit.server.logger.UserGuardLogger;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

@Component
public class UserGuardManager {
    private static Random rnd = new Random();
    private static final int NUMBER_OF_CHARS = 6;
    private static final String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final UserGuardPool userGuardPool;

    private final IAuthenticatedUserProvider authenticatedUserProvider;

    private final transient ApplicationContext applicationContext;

    private final long expirationTime;

    private Set<UserGuardCode> sentUserGuards = new HashSet<>();

    public UserGuardManager(UserGuardPool userGuardPool, IAuthenticatedUserProvider authenticatedUserProvider, ApplicationContext applicationContext,
                            @Value("${userguard.expiration}") String expirationTime) {
        this.userGuardPool = userGuardPool;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.applicationContext = applicationContext;

        long definedExpirationTime;
        if (expirationTime == null) {
            definedExpirationTime = UserGuardCode.DEFAULT_EXPIRATION_TIME;
        } else {
            try {
                definedExpirationTime = Long.parseLong(expirationTime);
            } catch (NumberFormatException e) {
                RestServerLogger.warning(this.getClass().getName(), "Property 'userguard.expiration' value '{}' is invalid", expirationTime);
                definedExpirationTime = UserGuardCode.DEFAULT_EXPIRATION_TIME;
            }
        }
        this.expirationTime = definedExpirationTime;
    }

    /**
     * Generate a random user guard with [0-9A-Z]*6
     *
     * @return the guard value
     */
    public String generateGuardCode() {
        final StringBuilder sb = new StringBuilder(NUMBER_OF_CHARS);
        for (int i = 0; i < NUMBER_OF_CHARS; i++) {
            sb.append(ALLOWED_CHARACTERS.charAt(rnd.nextInt(ALLOWED_CHARACTERS.length())));
        }
        return sb.toString();
    }


    public UserGuardCode getGuardCode(String uniqueId) {
        final IAuthenticatedUser authenticatedUser = authenticatedUserProvider.findByUniqueId(uniqueId).orElse(null);
        return getGuardCode(authenticatedUser);
    }

    public UserGuardCode getGuardCode(IAuthenticatedUser authenticatedUser) {
        if (authenticatedUser == null) {
            return null;
        }
        // Already stored and not expired authenticatedUser.
        UserGuardCode userGuard = userGuardPool.getKey(authenticatedUser);

        if (userGuard != null) {
            UserGuardLogger.info(this.getClass().getName(), "UserGuard for authenticated user '{}' already exists and is '{}'.",
                    authenticatedUser, userGuard);
            return userGuard;
        } else {
            // Create a new UserGuard
            do {
                userGuard = new UserGuardCode(generateGuardCode(), expirationTime);
                // Check that does not exists.
            } while (userGuardPool.getElementsById().containsKey(userGuard));
            userGuardPool.addElement(authenticatedUser, userGuard);
        }
        return userGuard;
    }

    public IAuthenticatedUser getAuthenticatedUser(UserGuardCode guardCode) {
        return userGuardPool.getElement(guardCode);
    }

    public IAuthenticatedUser getAuthenticatedUser(String guardCode) {
        return userGuardPool.getElement(userGuardPool.getUserGuardCode(guardCode));
    }

    private void verifyAlreadySent(UserGuardCode guardCode) throws SmsAlreadySentException {
        for (final UserGuardCode alreadySentUserGuard : new HashSet<>(sentUserGuards)) {
            // Purge old storage.
            if (!userGuardPool.existsGuardCode(alreadySentUserGuard)) {
                sentUserGuards.remove(alreadySentUserGuard);
                continue;
            }
            // Already sent.
            if (Objects.equals(alreadySentUserGuard, guardCode)) {
                throw new SmsAlreadySentException("Userguard already sent.");
            }
        }
    }
}
