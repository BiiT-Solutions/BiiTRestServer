package com.biit.server.security;

import com.biit.server.exceptions.BadRequestException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class AuthenticatedUserProvider implements IAuthenticatedUserProvider {

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static final Collection<? extends GrantedAuthority> AUTHORITIES = Arrays.asList(
            new SimpleGrantedAuthority("ROLE_USER"),
            new SimpleGrantedAuthority("ROLE_ADMIN")
    );

    private static int idCounter = 1;

    private final Collection<IAuthenticatedUser> usersOnMemory = new ArrayList<>();


    @Override
    public Optional<IAuthenticatedUser> findByUsername(String username) {
        return usersOnMemory.stream().filter(user -> Objects.equals(username, user.getUsername())).findAny();
    }

    @Override
    public Optional<IAuthenticatedUser> findByUID(String uid) {
        return usersOnMemory.stream().filter(user -> Objects.equals(uid, user.getUID())).findAny();
    }

    @Override
    public IAuthenticatedUser create(CreateUserRequest createUserRequest) {
        return createUser(createUserRequest.getUsername(), createUserRequest.getUniqueId(), createUserRequest.getName(),
                createUserRequest.getLastname(), createUserRequest.getPassword());
    }

    public void clear() {
        usersOnMemory.clear();
    }

    public IAuthenticatedUser createUser(String username, String uniqueId, String name, String lastName, String password) {
        if (findByUsername(username).isPresent()) {
            throw new BadRequestException(this.getClass(), "Username exists!");
        }

        final AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUsername(username);
        authenticatedUser.setAuthorities(AUTHORITIES);
        authenticatedUser.setUID(uniqueId);
        authenticatedUser.setName(name);
        authenticatedUser.setLastname(lastName);
        if (password != null) {
            authenticatedUser.setPassword(encoder.encode(password));
        }

        usersOnMemory.add(authenticatedUser);

        return authenticatedUser;
    }


    public Collection<IAuthenticatedUser> findAll() {
        return usersOnMemory;
    }

    public void delete(AuthenticatedUser authenticatedUser) {
        usersOnMemory.remove(authenticatedUser);
    }
}
