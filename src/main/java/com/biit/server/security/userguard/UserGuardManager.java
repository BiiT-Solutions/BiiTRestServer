package com.biit.server.security.userguard;

import com.biit.messagebird.exceptions.SmsAlreadySentException;
import com.biit.server.security.userguard.persistence.jpa.UserGuardCode;
import com.biit.server.logger.RestServerLogger;
import com.biit.server.logger.UserGuardLogger;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.userguard.persistence.IUserGuardRepository;
import com.biit.server.security.userguard.persistence.memory.GuardCode;
import com.biit.server.security.userguard.persistence.memory.UserGuardPool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class UserGuardManager {
    private static final Random rnd = new Random();
    private static final int NUMBER_OF_CHARS = 6;
    private static final String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final IUserGuardRepository userGuardRepository;

    private final IAuthenticatedUserProvider authenticatedUserProvider;


    private final long expirationTime;

    public UserGuardManager(IUserGuardRepository userGuardRepository, IAuthenticatedUserProvider authenticatedUserProvider,
                            @Value("${userguard.expiration:" + UserGuardPool.DEFAULT_USERGUARD_EXPIRATION_TIME + "}") String expirationTime) {
        this.userGuardRepository = userGuardRepository;
        this.authenticatedUserProvider = authenticatedUserProvider;

        long definedExpirationTime;
        if (expirationTime == null) {
            definedExpirationTime = GuardCode.DEFAULT_EXPIRATION_TIME;
        } else {
            try {
                definedExpirationTime = Long.parseLong(expirationTime);
            } catch (NumberFormatException e) {
                RestServerLogger.warning(this.getClass().getName(), "Property 'userguard.expiration' value '{}' is invalid", expirationTime);
                definedExpirationTime = GuardCode.DEFAULT_EXPIRATION_TIME;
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


    public IGuardCode getGuardCodeByUser(String userId) {
        final IAuthenticatedUser authenticatedUser = authenticatedUserProvider.findByUniqueId(userId).orElse(null);
        return getGuardCodeByUser(authenticatedUser);
    }

    public IGuardCode getGuardCodeByUser(IAuthenticatedUser authenticatedUser) {
        if (authenticatedUser == null) {
            return null;
        }
        // Already stored and not expired authenticatedUser.
        IGuardCode userGuard = userGuardRepository.findByUserId(authenticatedUser.getUniqueId());

        if (userGuard != null) {
            UserGuardLogger.info(this.getClass().getName(), "UserGuard for authenticated user '{}' already exists and is '{}'.",
                    authenticatedUser, userGuard);
            return userGuard;
        } else {
            // Create a new UserGuard
            String code = null;
            do {
                code = generateGuardCode();
                // Check that does not exists.
            } while (userGuardRepository.findByCode(code) != null);
            userGuard = new UserGuardCode(authenticatedUser.getUniqueId(), code, expirationTime);
            userGuardRepository.save(userGuard);
        }
        return userGuard;
    }

    public IGuardCode getUserGuard(String guardCode) {
        return userGuardRepository.findByCode(guardCode);
    }

    private void verifyAlreadySent(GuardCode guardCode) throws SmsAlreadySentException {
        if (getUserGuard(guardCode.getCode()) != null) {
            throw new SmsAlreadySentException("2FA code already sent.");
        }
    }
}
