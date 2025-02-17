package com.biit.server.security.providers;

import com.biit.messagebird.exceptions.SmsAlreadySentException;
import com.biit.server.logger.UserGuardLogger;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.userguard.UserGuardCode;
import com.biit.utils.pool.BasePool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class UserGuardProvider extends BasePool<String, UserGuardCode> {
    private static final Random RANDOM = new Random();
    private static final int NUMBER_OF_CHARS = 6;
    private static final String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    //Token expiration in minutes.
    private static final int TEMPORARY_TOKEN_DURATION = 2;
    private static final int TEMPORARY_TOKEN_DURATION_MILLIS = TEMPORARY_TOKEN_DURATION * 60 * 1000;


    private final List<IAuthenticatedUserProvider> authenticatedUserProviders;

    @Value("${userguard.expiration:" + TEMPORARY_TOKEN_DURATION_MILLIS + "}")
    private long expirationTime;


    public UserGuardProvider(List<IAuthenticatedUserProvider> authenticatedUserProviders) {
        this.authenticatedUserProviders = authenticatedUserProviders;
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
        if (authenticatedUser == null) {
            return null;
        }
        // Already stored and not expired authenticatedUser.
        UserGuardCode userGuard = getElement(authenticatedUser.getUID());

        if (userGuard != null) {
            UserGuardLogger.info(this.getClass(), "UserGuard for authenticated user '{}' already exists and is '{}'.",
                    authenticatedUser, userGuard);
            return userGuard;
        } else {
            // Create a new UserGuard
            String code;
            do {
                code = generateGuardCode();
                // Check that does not exist.
            } while (getUserGuard(code) != null);
            userGuard = new UserGuardCode(authenticatedUser.getUID(), code, expirationTime);
            addElement(userGuard, authenticatedUser.getUID());
        }
        return userGuard;
    }


    public UserGuardCode getUserGuard(String guardCode) {
        for (UserGuardCode userGuardCode : getAllPooledElements()) {
            if (userGuardCode.getUserCode().equals(guardCode)) {
                return userGuardCode;
            }
        }
        return null;
    }


    private void verifyAlreadySent(UserGuardCode guardCode) throws SmsAlreadySentException {
        if (getUserGuard(guardCode.getUserCode()) != null) {
            throw new SmsAlreadySentException("2FA code already sent.");
        }
    }


    @Override
    public long getExpirationTime() {
        return TEMPORARY_TOKEN_DURATION_MILLIS;
    }


    @Override
    public boolean isDirty(UserGuardCode element) {
        return false;
    }
}
