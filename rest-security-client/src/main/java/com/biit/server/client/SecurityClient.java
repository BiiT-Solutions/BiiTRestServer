package com.biit.server.client;


import com.biit.rest.client.RestGenericClient;
import com.biit.rest.exceptions.EmptyResultException;
import com.biit.rest.exceptions.InvalidResponseException;
import com.biit.rest.exceptions.UnprocessableEntityException;
import com.biit.server.client.user.AuthenticatedUser;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.model.AuthRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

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
            final String response = RestGenericClient.post(serverUrlConstructor.getSecurityServerUrl(), serverUrlConstructor.getJwt(), mapper.writeValueAsString(request));
            final IAuthenticatedUser user = mapper.readValue(response, new TypeReference<AuthenticatedUser>() {
            });
            return user.getPassword();
        } catch (JsonProcessingException e) {
            throw new InvalidResponseException(e);
        } catch (EmptyResultException e) {
            throw new RuntimeException(e);
        }
    }
}
