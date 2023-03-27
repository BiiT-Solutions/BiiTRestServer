package com.biit.server.rest;

import com.biit.server.exceptions.BadRequestException;
import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.rest.exceptions.InvalidPasswordException;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class AuthenticatedUserProvider implements IAuthenticatedUserProvider {
    private static final Collection<? extends GrantedAuthority> AUTHORITIES = Arrays.asList(
            new SimpleGrantedAuthority("USER"),
            new SimpleGrantedAuthority("ADMIN")
    );

    private static int idCounter = 1;

    private final Collection<IAuthenticatedUser> usersOnMemory = new ArrayList<>();


    @Override
    public Optional<IAuthenticatedUser> findByUsername(String username) {
        return usersOnMemory.stream().filter(user -> Objects.equals(username, user.getUsername())).findAny();
    }

    @Override
    public Optional<IAuthenticatedUser> findByUsername(String username, String applicationName) {
        return findByUsername(username);
    }

    @Override
    public Optional<IAuthenticatedUser> findByUID(String uid) {
        return usersOnMemory.stream().filter(user -> Objects.equals(uid, user.getUID())).findAny();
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
        authenticatedUser.setUID(idCounter++ + "");
        authenticatedUser.setAuthorities(AUTHORITIES);
        authenticatedUser.setFullName(fullName);
        authenticatedUser.setPassword(password);

        usersOnMemory.add(authenticatedUser);

        return authenticatedUser;
    }

    @Override
    public IAuthenticatedUser updateUser(CreateUserRequest createUserRequest) {
        throw new NotImplementedException("Method not needed for testing");
    }

    @Override
    public long count() {
        return usersOnMemory.size();
    }

    @Override
    public IAuthenticatedUser updatePassword(String username, String oldPassword, String newPassword) {
        IAuthenticatedUser user = usersOnMemory.stream().filter(iAuthenticatedUser -> iAuthenticatedUser.getUsername().equals(username)).findAny().orElseThrow(() ->
                new UserNotFoundException(this.getClass(), "User with username '" + username + "' does not exists"));

        //Check old password.
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new InvalidPasswordException(this.getClass(), "Provided password is incorrect!");
        }

        //Update new password.
        user.setPassword(newPassword);
        return user;
    }


    @Override
    public Collection<IAuthenticatedUser> findAll() {
        return usersOnMemory;
    }

    @Override
    public boolean deleteUser(String name, String username) {
        return delete(findByUsername(username).orElse(null));
    }

    @Override
    public Set<String> getRoles(String name, String organizationName, String applicationName) {
        return null;
    }

    @Override
    public boolean delete(IAuthenticatedUser authenticatedUser) {
        return usersOnMemory.remove(authenticatedUser);
    }

    public void delete(AuthenticatedUser authenticatedUser) {
        usersOnMemory.remove(authenticatedUser);
    }
}
