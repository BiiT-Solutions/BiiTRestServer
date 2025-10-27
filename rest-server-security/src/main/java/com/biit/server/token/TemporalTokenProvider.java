package com.biit.server.token;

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

import com.biit.server.exceptions.UserExpiredException;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.utils.pool.BasePool;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TemporalTokenProvider extends BasePool<String, TemporalToken> {

    static final String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz$-_.+!*";

    //Token expiration in minutes.
    private static final int TEMPORARY_TOKEN_DURATION = 2;
    private static final int TEMPORARY_TOKEN_DURATION_MILLIS = TEMPORARY_TOKEN_DURATION * 60 * 1000;

    private static final int TEMPORARY_LENGTH = 10;

    private static final SecureRandom RANDOM = new SecureRandom();


    public static String generateRandomToken(int targetStringLength) {
        final StringBuilder sb = new StringBuilder(targetStringLength);
        for (int i = 0; i < targetStringLength; i++) {
            sb.append(ALLOWED_CHARACTERS.charAt(RANDOM.nextInt(ALLOWED_CHARACTERS.length())));
        }
        return sb.toString();
    }


    public TemporalToken generateToken(IAuthenticatedUser user) {
        removeElement(user.getUID());
        //The Account has expired.
        if (user.getAccountExpirationTime() != null && LocalDateTime.now().isAfter(user.getAccountExpirationTime())) {
            throw new UserExpiredException(this.getClass(), "User account has expired!");
        }
        final String content = generateRandomToken(TEMPORARY_LENGTH);
        if (getKey(new TemporalToken(content)) != null) {
            return generateToken(user);
        }
        final TemporalToken temporalToken = new TemporalToken(user, LocalDateTime.now().plusMinutes(TEMPORARY_TOKEN_DURATION));
        temporalToken.setContent(content);
        addElement(temporalToken, user.getUID());
        return temporalToken;
    }


    public Optional<TemporalToken> findByUser(IAuthenticatedUser user) {
        //The Account has expired.
        if (user.getAccountExpirationTime() != null && LocalDateTime.now().isAfter(user.getAccountExpirationTime())) {
            throw new UserExpiredException(this.getClass(), "User account has expired!");
        }
        final TemporalToken temporalToken = getElement(user.getUID());
        if (temporalToken == null) {
            return Optional.empty();
        }
        return Optional.of(temporalToken);
    }

    public void addTemporalToken(TemporalToken temporalToken) {
        addElement(temporalToken, temporalToken.getUserUUID(), temporalToken.getCreatedAt());
    }


    public Optional<TemporalToken> findByContent(String content) {
        for (TemporalToken temporalToken : getAllPooledElements()) {
            if (temporalToken.getContent().equals(content)) {
                return Optional.of(temporalToken);
            }
        }
        return Optional.empty();
    }

    @Override
    public long getExpirationTime() {
        return TEMPORARY_TOKEN_DURATION_MILLIS;
    }

    @Override
    public boolean isDirty(TemporalToken element) {
        return false;
    }
}
