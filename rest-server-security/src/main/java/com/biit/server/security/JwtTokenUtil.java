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

    private final NetworkController networkController;

    private final String jwtSecret;
    private final long jwtExpiration;

    @Autowired
    public JwtTokenUtil(@Value("${jwt.secret}") String jwtSecret, @Value("${jwt.expiration}") String jwtExpiration, NetworkController networkController) {
        this.jwtSecret = jwtSecret;
        this.networkController = networkController;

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
                .setSubject(format("%s,%s,%s,%s", user.getUID(), user.getUsername(), userIp, networkController.getHostMac()))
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
            return claims.getSubject().split(",")[0];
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
        return claims.getSubject().split(",")[1];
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
            return claims.getSubject().split(",")[2];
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
            return claims.getSubject().split(",")[3];
        } catch (Exception e) {
            RestServerLogger.warning(this.getClass().getName(), "No filed 'host MAC' on JWT token!");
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
