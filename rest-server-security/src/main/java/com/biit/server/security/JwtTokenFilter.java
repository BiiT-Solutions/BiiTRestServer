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


import com.biit.server.exceptions.InvalidApplicationException;
import com.biit.server.exceptions.InvalidIpException;
import com.biit.server.exceptions.InvalidJwtException;
import com.biit.server.exceptions.InvalidMacException;
import com.biit.server.exceptions.RevokedJwtException;
import com.biit.server.logger.JwtFilterLogger;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.rest.NetworkController;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final String[] HEADERS_TO_TRY = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"};

    private final JwtTokenUtil jwtTokenUtil;
    private final List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> authenticatedUserProviders;

    private final boolean checkClientIp;

    private final String jwtApplication;

    private final NetworkController networkController;

    private final RevokedTokensController revokedTokensController;

    @Autowired
    public JwtTokenFilter(@Value("${jwt.ip.check:false}") String checkClientIp, @Value("${spring.application.name:null}") String jwtApplication,
                          JwtTokenUtil jwtTokenUtil,
                          List<IAuthenticatedUserProvider<? extends IAuthenticatedUser>> authenticatedUserProviders,
                          NetworkController networkController,
                          RevokedTokensController revokedTokensController) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.jwtApplication = jwtApplication;
        this.authenticatedUserProviders = authenticatedUserProviders;
        this.checkClientIp = Boolean.parseBoolean(checkClientIp);
        this.networkController = networkController;
        this.revokedTokensController = revokedTokensController;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        // Get authorization header and validate
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (ObjectUtils.isEmpty(header) || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            if (request.getContextPath() != null && (!request.getContextPath().contains("health-check"))) {
                JwtFilterLogger.debug(this.getClass(), "No Bearer token found on headers");
            }
            return;
        }

        // Get jwt token and validate
        final String token = header.split(" ")[1].trim();
        if (!jwtTokenUtil.validate(token)) {
            JwtFilterLogger.errorMessage(this.getClass(), "JWT token invalid!");
            try {
                chain.doFilter(request, response);
            } catch (Exception e) {
                //No other filters validates it.
                throw new InvalidJwtException(this.getClass(), "Invalid JWT token issued.");
            }
            return;
        }

        if (JwtFilterLogger.isDebugEnabled()) {
            JwtFilterLogger.debug(this.getClass(), """

                            JWT Obtained:
                            \tExpiration date: '{}'
                            \tUser id: '{}'
                            \tUsername: '{}'
                            \tApplication: '{}'
                            \tIp: '{}'
                            \tMAC: '{}'

                            """,
                    jwtTokenUtil.getExpirationDate(token), jwtTokenUtil.getUserId(token), jwtTokenUtil.getUsername(token),
                    jwtTokenUtil.getApplication(token), jwtTokenUtil.getUserIp(token), jwtTokenUtil.getHostMac(token));
        }

        if (revokedTokensController.isRevoked(token)) {
            throw new RevokedJwtException(this.getClass(), "Token for user '" + jwtTokenUtil.getUsername(token) + "' has been revoked.");
        }

        if (!Objects.equals(jwtApplication, jwtTokenUtil.getApplication(token))) {
            throw new InvalidApplicationException(this.getClass(),
                    "This token is issued for '" + jwtTokenUtil.getApplication(token) + "' and this is '" + jwtApplication + "'.");
        }

        // Get user identity and set it on the spring security context
        IAuthenticatedUser userDetails = null;

        for (IAuthenticatedUserProvider<? extends IAuthenticatedUser> authenticatedUserProvider : authenticatedUserProviders) {
            userDetails = authenticatedUserProvider.findByUsername(jwtTokenUtil.getUsername(token), jwtApplication).orElse(null);
            if (userDetails != null) {
                break;
            }
        }

        final UsernamePasswordAuthenticationToken
                authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null,
                userDetails == null ? new ArrayList<>() : userDetails.getAuthorities()
        );

        final String userTokenIp = jwtTokenUtil.getUserIp(token);
        if (checkClientIp && (userTokenIp == null || userTokenIp.isEmpty() || !getClientIpAddress(request).contains(userTokenIp))) {
            throw new InvalidIpException(this.getClass(), "User token issued for ip '" + userTokenIp + "'.");
        }

        final String hostMac = networkController.getHostMac();
        if (checkClientIp && hostMac != null && !hostMac.isEmpty() && !Objects.equals(jwtTokenUtil.getHostMac(token), hostMac)) {
            throw new InvalidMacException(this.getClass(), "User token issued for ip '" + userTokenIp + "'.");
        }

        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(request, response);
    }

    private List<String> getClientIpAddress(HttpServletRequest request) {
        for (final String header : HEADERS_TO_TRY) {
            final String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.contains(",") ? Arrays.asList(ip.split(",")) : Collections.singletonList(ip);
            }
        }

        return Collections.singletonList(request.getRemoteAddr());
    }
}
