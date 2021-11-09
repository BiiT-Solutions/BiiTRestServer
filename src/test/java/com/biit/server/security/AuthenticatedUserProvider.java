package com.biit.server.security;

import com.biit.server.exceptions.BadRequestException;
import com.biit.server.security.rest.dto.CreateUserRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Repository
public class AuthenticatedUserProvider implements IAuthenticatedUserProvider {
    private static final Collection<? extends GrantedAuthority> AUTHORITIES = Arrays.asList(
            new SimpleGrantedAuthority("ROLE_USER"),
            new SimpleGrantedAuthority("ROLE_ADMIN")
    );

    private final Collection<IAuthenticatedUser> usersOnMemory = new ArrayList<>();


    @Override
    public Optional<IAuthenticatedUser> findByUsername(String username) {
        return usersOnMemory.stream().filter(user -> Objects.equals(username, user.getUsername())).findAny();
    }

    @Override
    public Optional<IAuthenticatedUser> findByUniqueId(String uniqueId) {
        return usersOnMemory.stream().filter(user -> Objects.equals(uniqueId, user.getUniqueId())).findAny();
    }

    @Override
    public IAuthenticatedUser create(CreateUserRequest createUserRequest) {
        return createUser(createUserRequest.getUsername(), createUserRequest.getFullName(), createUserRequest.getPassword());
    }

    public void clear() {
        usersOnMemory.clear();
    }

    public IAuthenticatedUser createUser(String username, String fullName, String password) {
        if (findByUsername(username).isPresent()) {
            throw new BadRequestException(this.getClass(), "Username exists!");
        }

        final AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUsername(username);
        authenticatedUser.setUniqueId(generateRandomId());
        authenticatedUser.setAuthorities(AUTHORITIES);
        authenticatedUser.setFullName(fullName);
        authenticatedUser.setPassword(password);

        usersOnMemory.add(authenticatedUser);

        return authenticatedUser;
    }

    private String generateRandomId() {
        byte[] array = new byte[7]; // length is bounded by 7
        new Random().nextBytes(array);
        return new String(array, StandardCharsets.UTF_8);
    }
}
