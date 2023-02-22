package com.biit.server.security;

import com.biit.server.logger.RestServerLogger;
import com.biit.server.security.rest.NetworkController;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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
                RestServerLogger.warning(this.getClass().getName(), "jwt.expiration value '{}' is invalid", jwtExpiration);
                calculatedJwtExpiration = JWT_EXPIRATION;
            }
        }
        this.jwtExpiration = calculatedJwtExpiration;
    }

    public String generateAccessToken(IAuthenticatedUser user, String userIp) {
        return Jwts.builder()
                .setSubject(format("%s,%s,%s,%s,%s", user.getUID(), user.getUsername(), jwtApplication, userIp, networkController.getHostMac()))
                .setIssuer(JWT_ISSUER)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration)) // 1 week
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public String getUserId(String token) {
        final Claims claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();

        try {
            return claims.getSubject().split(",")[USER_ID];
        } catch (Exception e) {
            RestServerLogger.warning(this.getClass().getName(), "No filed 'user id' on JWT token!");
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
            RestServerLogger.warning(this.getClass().getName(), "No filed 'user name' on JWT token!");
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
            RestServerLogger.warning(this.getClass().getName(), "No filed 'user IP' on JWT token!");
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
            RestServerLogger.warning(this.getClass().getName(), "No filed 'host MAC' on JWT token!");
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
            RestServerLogger.warning(this.getClass().getName(), "No filed 'application' on JWT token!");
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

    public boolean validate(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (SignatureException ex) {
            RestServerLogger.errorMessage(this.getClass().getName(), "Invalid JWT signature '{}'", ex.getMessage());
        } catch (MalformedJwtException ex) {
            RestServerLogger.errorMessage(this.getClass().getName(), "Invalid JWT token '{}'", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            RestServerLogger.errorMessage(this.getClass().getName(), "Expired JWT token '{}'", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            RestServerLogger.errorMessage(this.getClass().getName(), "Unsupported JWT token '{}'", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            RestServerLogger.errorMessage(this.getClass().getName(), "JWT claims string is empty '{}'", ex.getMessage());
        }
        return false;
    }

}
