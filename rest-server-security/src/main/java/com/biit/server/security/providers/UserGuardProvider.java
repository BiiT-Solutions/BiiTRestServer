package com.biit.server.security.providers;

import com.biit.messagebird.exceptions.SmsAlreadySentException;
import com.biit.server.logger.RestServerLogger;
import com.biit.server.logger.UserGuardLogger;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.persistence.UserGuardCodeRepository;
import com.biit.server.security.userguard.UserGuardCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Random;

@Component
public class UserGuardProvider {
    private static final Random RANDOM = new Random();
    private static final int NUMBER_OF_CHARS = 6;
    private static final String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final UserGuardCodeRepository userGuardCodeRepository;

    private final List<IAuthenticatedUserProvider> authenticatedUserProviders;


    private final long expirationTime;

    public UserGuardProvider(@Autowired(required = false) UserGuardCodeRepository userGuardCodeRepository,
                             List<IAuthenticatedUserProvider> authenticatedUserProviders,
                             @Value("${userguard.expiration:" + UserGuardCode.DEFAULT_EXPIRATION_TIME + "}") String expirationTime) {
        this.userGuardCodeRepository = userGuardCodeRepository;
        this.authenticatedUserProviders = authenticatedUserProviders;

        long definedExpirationTime;
        if (expirationTime == null) {
            definedExpirationTime = UserGuardCode.DEFAULT_EXPIRATION_TIME;
        } else {
            try {
                definedExpirationTime = Long.parseLong(expirationTime);
            } catch (NumberFormatException e) {
                RestServerLogger.warning(this.getClass(), "Property 'userguard.expiration' value '{}' is invalid", expirationTime);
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
            sb.append(ALLOWED_CHARACTERS.charAt(RANDOM.nextInt(ALLOWED_CHARACTERS.length())));
        }
        return sb.toString();
    }


    public UserGuardCode getGuardCodeByUser(String userId) {
        // Get user identity and set it on the spring security context
        IAuthenticatedUser authenticatedUser = null;

        for (IAuthenticatedUserProvider authenticatedUserProvider : authenticatedUserProviders) {
            authenticatedUser = authenticatedUserProvider.findByUID(userId).orElse(null);
            if (authenticatedUser != null) {
                break;
            }
        }

        return getGuardCodeByUser(authenticatedUser);
    }

    public UserGuardCode getGuardCodeByUser(IAuthenticatedUser authenticatedUser) {
        if (userGuardCodeRepository == null) {
            return null;
        }
        userGuardCodeRepository.deleteByExpirationTimeLessThan(new Date().getTime());
        if (authenticatedUser == null) {
            return null;
        }
        // Already stored and not expired authenticatedUser.
        UserGuardCode userGuard = userGuardCodeRepository.findByUserId(authenticatedUser.getUID());

        if (userGuard != null) {
            UserGuardLogger.info(this.getClass(), "UserGuard for authenticated user '{}' already exists and is '{}'.",
                    authenticatedUser, userGuard);
            return userGuard;
        } else {
            // Create a new UserGuard
            String code = null;
            do {
                code = generateGuardCode();
                // Check that does not exist.
            } while (userGuardCodeRepository.findByUserCode(code) != null);
            userGuard = new UserGuardCode(authenticatedUser.getUID(), code, expirationTime);
            userGuardCodeRepository.save(userGuard);
        }
        return userGuard;
    }

    public UserGuardCode getUserGuard(String guardCode) {
        if (userGuardCodeRepository == null) {
            return null;
        }
        userGuardCodeRepository.deleteByExpirationTimeLessThan(new Date().getTime());
        return userGuardCodeRepository.findByUserCode(guardCode);
    }

    private void verifyAlreadySent(UserGuardCode guardCode) throws SmsAlreadySentException {
        if (getUserGuard(guardCode.getUserCode()) != null) {
            throw new SmsAlreadySentException("2FA code already sent.");
        }
    }
}
