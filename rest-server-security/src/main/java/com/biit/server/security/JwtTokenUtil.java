package com.biit.server.security;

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

import com.biit.server.logger.JwtFilterLogger;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.rest.NetworkController;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static java.lang.String.format;

@Component
public class JwtTokenUtil {
    private static final String JWT_ISSUER = "com.biit";
    private static final long JWT_EXPIRATION = 604800000;

    private static final int USER_ID = 0;

    private static final int USER_NAME = 1;

    private static final int USER_APPLICATION = 2;

    private static final int USER_IP = 3;

    private static final int USER_MAC = 4;


    private final NetworkController networkController;

    private final String jwtSecret;
    private final long jwtExpiration;

    private final String jwtApplication;

    @Autowired
    public JwtTokenUtil(@Value("${jwt.secret}") String jwtSecret, @Value("${jwt.expiration}") String jwtExpiration,
                        @Value("${spring.application.name:null}") String jwtApplication,
                        NetworkController networkController) {
        this.jwtSecret = jwtSecret;
        this.networkController = networkController;
        this.jwtApplication = jwtApplication;

        long calculatedJwtExpiration;
        if (jwtExpiration == null) {
            calculatedJwtExpiration = JWT_EXPIRATION;
        } else {
            try {
                calculatedJwtExpiration = Long.parseLong(jwtExpiration);
            } catch (NumberFormatException e) {
                JwtFilterLogger.warning(this.getClass(), "jwt.expiration value '{}' is invalid", jwtExpiration);
                calculatedJwtExpiration = JWT_EXPIRATION;
            }
        }
        this.jwtExpiration = calculatedJwtExpiration;
    }

    public String generateAccessToken(IAuthenticatedUser user, String userIp) {
        return generateAccessToken(user.getUID(), user.getUsername(), user.getAccountExpirationTime(), userIp);
    }

    public String generateAccessToken(String uid, String username, LocalDateTime accountExpiration, String ip) {
        return Jwts.builder()
                .setSubject(format("%s,%s,%s,%s,%s", uid, username, jwtApplication, ip, networkController.getHostMac()))
                .setIssuer(JWT_ISSUER)
                .setIssuedAt(new Date())
                .setExpiration(new Date(accountExpiration == null ? System.currentTimeMillis() + jwtExpiration // 1 week
                        //Or when the account expires if less than one week.
                        : Math.min(Date.from(accountExpiration.atZone(ZoneId.systemDefault()).toInstant()).getTime(),
                        System.currentTimeMillis() + jwtExpiration)))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }


    /**
     * Gets current expiration time in milliseconds.
     *
     * @return unix epoch time in milliseconds.
     */
    public long getJwtExpirationTime() {
        return (System.currentTimeMillis() + jwtExpiration);
    }

    public String getUserId(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();

        try {
            return claims.getSubject().split(",")[USER_ID];
        } catch (Exception e) {
            JwtFilterLogger.warning(this.getClass(), "No field 'user id' on JWT token!");
            return null;
        }
    }

    public String getUsername(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();

        try {
            return claims.getSubject().split(",")[USER_NAME];
        } catch (Exception e) {
            JwtFilterLogger.warning(this.getClass(), "No field 'user name' on JWT token!");
            return null;
        }
    }

    public String getUserIp(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
        try {
            return claims.getSubject().split(",")[USER_IP];
        } catch (Exception e) {
            JwtFilterLogger.warning(this.getClass(), "No field 'user IP' on JWT token!");
            return null;
        }
    }

    public String getHostMac(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
        try {
            return claims.getSubject().split(",")[USER_MAC];
        } catch (Exception e) {
            JwtFilterLogger.warning(this.getClass(), "No field 'host MAC' on JWT token!");
            return null;
        }
    }

    public String getApplication(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();

        try {
            return claims.getSubject().split(",")[USER_APPLICATION];
        } catch (Exception e) {
            JwtFilterLogger.warning(this.getClass(), "No field 'application' on JWT token!");
            return null;
        }
    }

    public Date getExpirationDate(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();

        return claims.getExpiration();
    }

    public Date getIssuedDate(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();

        return claims.getIssuedAt();
    }

    public boolean validate(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (SignatureException ex) {
            JwtFilterLogger.errorMessage(this.getClass(), "Invalid JWT signature '{}' on '{}'", ex.getMessage(), token);
        } catch (MalformedJwtException ex) {
            JwtFilterLogger.errorMessage(this.getClass(), "Invalid JWT token '{}' on '{}'", ex.getMessage(), token);
        } catch (ExpiredJwtException ex) {
            JwtFilterLogger.errorMessage(this.getClass(), "Expired JWT token '{}' on '{}'", ex.getMessage(), token);
        } catch (UnsupportedJwtException ex) {
            JwtFilterLogger.errorMessage(this.getClass(), "Unsupported JWT token '{}' on '{}'", ex.getMessage(), token);
        } catch (IllegalArgumentException ex) {
            JwtFilterLogger.errorMessage(this.getClass(), "JWT claims string is empty '{}' on '{}'", ex.getMessage(), token);
        }
        return false;
    }

    public long getJwtDuration() {
        return jwtExpiration;
    }

}
