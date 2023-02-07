package com.biit.server.client;


import com.biit.rest.client.ResponseHeader;
import com.biit.rest.client.RestGenericClient;
import com.biit.rest.exceptions.EmptyResultException;
import com.biit.rest.exceptions.InvalidResponseException;
import com.biit.rest.exceptions.UnprocessableEntityException;
import com.biit.server.client.exceptions.NoJwtFoundException;
import com.biit.server.security.model.AuthRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;

@Service
public class SecurityClient {

    private final ServerUrlConstructor serverUrlConstructor;

    private final ObjectMapper mapper;

    public SecurityClient(ServerUrlConstructor serverUrlConstructor, ObjectMapper mapper) {
        this.serverUrlConstructor = serverUrlConstructor;
        this.mapper = mapper;
    }

    public String getJwt(AuthRequest request) throws UnprocessableEntityException, InvalidResponseException {
        try {
            try (final Response response = RestGenericClient.post(serverUrlConstructor.getSecurityServerUrl(), serverUrlConstructor.getJwt(),
                    mapper.writeValueAsString(request))) {
                final MultivaluedMap<String, Object> headers = response.getHeaders();
                if (headers.get(ResponseHeader.AUTHORIZATION.getTag()) == null || headers.get(ResponseHeader.AUTHORIZATION.getTag()).isEmpty()) {
                    throw new NoJwtFoundException("No authorization header found!");
                }
                return (String) headers.get(ResponseHeader.AUTHORIZATION.getTag()).get(0);
            }
        } catch (JsonProcessingException e) {
            throw new InvalidResponseException(e);
        } catch (EmptyResultException e) {
            throw new RuntimeException(e);
        }
    }
}
