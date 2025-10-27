package com.biit.server.client;

/*-
 * #%L
 * Rest Server Security Client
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


import com.biit.rest.client.Header;
import com.biit.rest.client.RequestHeader;
import com.biit.rest.client.ResponseHeader;
import com.biit.rest.client.RestGenericClient;
import com.biit.rest.exceptions.EmptyResultException;
import com.biit.rest.exceptions.InvalidResponseException;
import com.biit.rest.exceptions.NotAuthorizedException;
import com.biit.rest.exceptions.UnprocessableEntityException;
import com.biit.server.client.exceptions.NoJwtFoundException;
import com.biit.server.client.logger.RestServerClientLogger;
import com.biit.server.security.model.AuthRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class SecurityClient {

    private final ServerUrlConstructor serverUrlConstructor;

    private final ObjectMapper mapper;

    private final String jwtUser;
    private final String jwtPassword;

    private Map<String, String> serversJwt = new HashMap<>();

    public SecurityClient(ServerUrlConstructor serverUrlConstructor, ObjectMapper mapper,
                          @Value("${jwt.user:null}") String jwtUser, @Value("${jwt.password:null}") String jwtPassword) {
        this.serverUrlConstructor = serverUrlConstructor;
        this.mapper = mapper;
        this.jwtUser = jwtUser;
        this.jwtPassword = jwtPassword;
    }

    private String getJwtKey(String target, String path) {
        return RestGenericClient.parseTarget(target) + RestGenericClient.getContextPath(path);
    }

    private synchronized void setStoredJwt(String target, String path, String jwt) {
        RestServerClientLogger.debug(this.getClass(), "Setting for '{}' the JWT '{}'.",
                getJwtKey(target, path), jwt);
        serversJwt.put(RestGenericClient.parseTarget(target), jwt);
    }

    public synchronized String getStoredJwt(String target, String path) {
        if (serversJwt.get(getJwtKey(target, path)) == null) {
            RestServerClientLogger.debug(this.getClass(), "No JWT found for '{}'.", RestGenericClient.parseTarget(target));
            setStoredJwt(target, path, getJwt(target, serverUrlConstructor.getJwt(), jwtUser, jwtPassword));
        }
        return serversJwt.get(RestGenericClient.parseTarget(target));
    }

    /**
     * Gets JWT from the user and password provided by the application.properties.
     *
     * @param target the server
     * @return the Json Web Token
     * @throws UnprocessableEntityException
     * @throws InvalidResponseException
     */
    public String getJwt(String target) throws UnprocessableEntityException, InvalidResponseException {
        if (jwtUser == null || jwtPassword == null) {
            throw new NotAuthorizedException("JWT User and password not set!");
        }
        return getJwt(target, serverUrlConstructor.getJwt(), new AuthRequest(jwtUser, jwtPassword));
    }

    public String getJwt(String target, String username, String password) throws UnprocessableEntityException, InvalidResponseException {
        return getJwt(target, serverUrlConstructor.getJwt(), new AuthRequest(username, password));
    }

    public String getJwt(String target, String path, String username, String password) throws UnprocessableEntityException, InvalidResponseException {
        return getJwt(target, path, new AuthRequest(username, password));
    }

    public String getJwt(String target, AuthRequest request) throws UnprocessableEntityException, InvalidResponseException {
        return getJwt(target, serverUrlConstructor.getJwt(), request);
    }

    public String getJwt(String target, String path, AuthRequest request) throws UnprocessableEntityException, InvalidResponseException {
        try {
            try (Response response = RestGenericClient.post(target, path, mapper.writeValueAsString(request))) {
                final MultivaluedMap<String, Object> headers = response.getHeaders();
                if (headers.get(ResponseHeader.AUTHORIZATION.getTag()) == null || headers.get(ResponseHeader.AUTHORIZATION.getTag()).isEmpty()) {
                    throw new NoJwtFoundException("No authorization header found!");
                }
                final String jwt = (String) headers.get(ResponseHeader.AUTHORIZATION.getTag()).get(0);
                setStoredJwt(target, path, jwt);
                return jwt;
            }
        } catch (JsonProcessingException e) {
            throw new InvalidResponseException(e);
        } catch (EmptyResultException e) {
            throw new RuntimeException(e);
        } catch (NotAuthorizedException e) {
            RestServerClientLogger.warning(this.getClass(),
                    "JWT cannot be obtained. Please check the parameters 'jwt.user' and 'jwt.password' on your application.properties.");
            throw e;
        }
    }

    public Response post(String target, String path, String message)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return post(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, null, null, true);
    }

    public Response post(String target, String path, String message, Map<String, Object> parameters, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return post(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, parameters, headers, true);
    }

    public Response post(String target, String path, String message, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return post(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, null, headers, true);
    }

    public Response post(String target, String path, String message, String requestType, String messageType)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return post(target, path, message, requestType, messageType, null, null, true);
    }

    public Response post(String target, String path, String message, String requestType, String messageType,
                         List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return post(target, path, message, requestType, messageType, null, headers, true);
    }

    public Response post(String target, String path, String message, String requestType, String messageType,
                         Map<String, Object> parameters, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return post(target, path, message, requestType, messageType, parameters, headers, true);
    }

    private Response post(String target, String path, String message, String requestType, String messageType,
                          Map<String, Object> parameters, List<Header> headers, boolean getNewJwtIfNeeded)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        try {
            headers = completeHeaders(target, path, headers);
            return RestGenericClient.post(target, path, message, requestType, messageType, null, null, parameters, headers);
        } catch (NotAuthorizedException e) {
            if (!getNewJwtIfNeeded) {
                RestServerClientLogger.severe(this.getClass(), "Failed to obtain a valid JWT");
                throw e;
            }
            //Maybe JWT has expired.
            RestServerClientLogger.debug(this.getClass(), "Not authorized. Renewing the JWT.");
            if (headers != null) {
                headers.removeIf(header -> Objects.equals(header.getName(), RequestHeader.AUTHORIZATION.getTag()));
            }
            setStoredJwt(target, path, getJwt(target, path, jwtUser, jwtPassword));
            return post(target, path, message, requestType, messageType, parameters, headers, false);
        }
    }

    public Response get(String target, String path) {
        return get(target, path, MediaType.APPLICATION_JSON, null, null, true);
    }

    public Response get(String target, String path, Map<String, Object> parameters, List<Header> headers) {
        return get(target, path, MediaType.APPLICATION_JSON, parameters, headers, true);
    }

    public Response get(String target, String path, List<Header> headers) {
        return get(target, path, MediaType.APPLICATION_JSON, null, headers, true);
    }

    public Response get(String target, String path, String messageType) {
        return get(target, path, messageType, null, null, true);
    }

    public Response get(String target, String path, String messageType,
                        List<Header> headers) {
        return get(target, path, messageType, null, headers, true);
    }

    public Response get(String target, String path, String messageType,
                        Map<String, Object> parameters, List<Header> headers) {
        return get(target, path, messageType, parameters, headers, true);
    }

    private Response get(String target, String path, String messageType,
                         Map<String, Object> parameters, List<Header> headers, boolean getNewJwtIfNeeded)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        try {
            headers = completeHeaders(target, path, headers);
            return RestGenericClient.get(target, path, messageType, null, null, parameters, headers);
        } catch (NotAuthorizedException e) {
            if (!getNewJwtIfNeeded) {
                RestServerClientLogger.severe(this.getClass(), "Failed to obtain a valid JWT");
                throw e;
            }
            //Maybe JWT has expired.
            RestServerClientLogger.debug(this.getClass(), "Not authorized. Renewing the JWT.");
            if (headers != null) {
                headers.removeIf(header -> Objects.equals(header.getName(), RequestHeader.AUTHORIZATION.getTag()));
            }
            setStoredJwt(target, path, getJwt(target, path, jwtUser, jwtPassword));
            return get(target, path, messageType, parameters, headers, false);
        }
    }

    public Response delete(String target, String path) {
        return delete(target, path, MediaType.APPLICATION_JSON, null, null, true);
    }

    public Response delete(String target, String path, Map<String, Object> parameters, List<Header> headers) {
        return delete(target, path, MediaType.APPLICATION_JSON, parameters, headers, true);
    }


    public Response delete(String target, String path, List<Header> headers) {
        return delete(target, path, MediaType.APPLICATION_JSON, null, headers, true);
    }

    public Response delete(String target, String path, String messageType,
                           Map<String, Object> parameters, List<Header> headers) {
        return delete(target, path, messageType, parameters, headers, true);
    }

    private Response delete(String target, String path, String messageType,
                            Map<String, Object> parameters, List<Header> headers, boolean getNewJwtIfNeeded)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        try {
            headers = completeHeaders(target, path, headers);
            return RestGenericClient.delete(target, path, messageType, null, null, parameters, headers);
        } catch (NotAuthorizedException e) {
            if (!getNewJwtIfNeeded) {
                RestServerClientLogger.severe(this.getClass(), "Failed to obtain a valid JWT");
                throw e;
            }
            //Maybe JWT has expired.
            RestServerClientLogger.debug(this.getClass(), "Not authorized. Renewing the JWT.");
            if (headers != null) {
                headers.removeIf(header -> Objects.equals(header.getName(), RequestHeader.AUTHORIZATION.getTag()));
            }
            setStoredJwt(target, path, getJwt(target, path, jwtUser, jwtPassword));
            return delete(target, path, messageType, parameters, headers, false);
        }
    }

    public Response put(String target, String path, String message)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return put(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, null, null, true);
    }

    public Response put(String target, String path, String message, Map<String, Object> parameters, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return put(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, parameters, headers, true);
    }

    public Response put(String target, String path, String message, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return put(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, null, headers, true);
    }

    public Response put(String target, String path, String message, String requestType, String messageType)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return put(target, path, message, requestType, messageType, null, null, true);
    }

    public Response put(String target, String path, String message, String requestType, String messageType,
                        List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return put(target, path, message, requestType, messageType, null, headers, true);
    }

    public Response put(String target, String path, String message, String requestType, String messageType,
                        Map<String, Object> parameters, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return put(target, path, message, requestType, messageType, parameters, headers, true);
    }

    private Response put(String target, String path, String message, String requestType, String messageType,
                         Map<String, Object> parameters, List<Header> headers, boolean getNewJwtIfNeeded)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        try {
            headers = completeHeaders(target, path, headers);
            return RestGenericClient.put(target, path, message, requestType, messageType, null, null, parameters, headers);
        } catch (NotAuthorizedException e) {
            if (!getNewJwtIfNeeded) {
                RestServerClientLogger.severe(this.getClass(), "Failed to obtain a valid JWT");
                throw e;
            }
            //Maybe JWT has expired.
            RestServerClientLogger.debug(this.getClass(), "Not authorized. Renewing the JWT.");
            if (headers != null) {
                headers.removeIf(header -> Objects.equals(header.getName(), RequestHeader.AUTHORIZATION.getTag()));
            }
            setStoredJwt(target, path, getJwt(target, path, jwtUser, jwtPassword));
            return put(target, path, message, requestType, messageType, parameters, headers, false);
        }
    }


    public Response patch(String target, String path, String message)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return patch(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, null, null, true);
    }

    public Response patch(String target, String path, String message, Map<String, Object> parameters, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return patch(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, parameters, headers, true);
    }

    public Response patch(String target, String path, String message, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return patch(target, path, message, MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, null, headers, true);
    }

    public Response patch(String target, String path, String message, String requestType, String messageType)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return patch(target, path, message, requestType, messageType, null, null, true);
    }

    public Response patch(String target, String path, String message, String requestType, String messageType,
                          List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return patch(target, path, message, requestType, messageType, null, headers, true);
    }

    public Response patch(String target, String path, String message, String requestType, String messageType,
                          Map<String, Object> parameters, List<Header> headers)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        return patch(target, path, message, requestType, messageType, parameters, headers, true);
    }

    private Response patch(String target, String path, String message, String requestType, String messageType,
                           Map<String, Object> parameters, List<Header> headers, boolean getNewJwtIfNeeded)
            throws UnprocessableEntityException, EmptyResultException, NotAuthorizedException {
        try {
            headers = completeHeaders(target, path, headers);
            return RestGenericClient.patch(target, path, message, requestType, messageType, null, null, parameters, headers);
        } catch (NotAuthorizedException e) {
            if (!getNewJwtIfNeeded) {
                RestServerClientLogger.severe(this.getClass(), "Failed to obtain a valid JWT");
                throw e;
            }
            //Maybe JWT has expired.
            RestServerClientLogger.debug(this.getClass(), "Not authorized. Renewing the JWT.");
            if (headers != null) {
                headers.removeIf(header -> Objects.equals(header.getName(), RequestHeader.AUTHORIZATION.getTag()));
            }
            setStoredJwt(target, path, getJwt(target, path, jwtUser, jwtPassword));
            return patch(target, path, message, requestType, messageType, parameters, headers, false);
        }
    }

    private List<Header> completeHeaders(String target, String path, List<Header> headers) {
        if (headers == null) {
            headers = new ArrayList<>();
        }
        if (headers.stream().noneMatch(header -> Objects.equals(header.getName(), RequestHeader.AUTHORIZATION.getTag()))) {
            headers.add(new Header(RequestHeader.AUTHORIZATION.getTag(), "Bearer " + getStoredJwt(target, path)));
        }
        return headers;
    }
}
