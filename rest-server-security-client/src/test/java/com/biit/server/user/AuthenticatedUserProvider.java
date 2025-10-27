package com.biit.server.user;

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

import com.biit.server.client.user.AuthenticatedUser;
import com.biit.server.exceptions.BadRequestException;
import com.biit.server.exceptions.UserNotFoundException;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.IAuthenticatedUserProvider;
import com.biit.server.security.rest.exceptions.InvalidPasswordException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Repository
public class AuthenticatedUserProvider implements IAuthenticatedUserProvider<IAuthenticatedUser> {

    @Value("${bcrypt.salt:}")
    private String bcryptSalt;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static final Collection<? extends GrantedAuthority> AUTHORITIES = Arrays.asList(
            new SimpleGrantedAuthority("USER"),
            new SimpleGrantedAuthority("ADMIN")
    );

    private final List<IAuthenticatedUser> usersOnMemory = new ArrayList<>();


    @Override
    public Optional<IAuthenticatedUser> findByUsername(String username) {
        return usersOnMemory.stream().filter(user -> Objects.equals(username, user.getUsername())).findAny();
    }

    @Override
    public Optional<IAuthenticatedUser> findByUsername(String username, String applicationName) {
        return findByUsername(username);
    }

    @Override
    public Optional<IAuthenticatedUser> findByEmailAddress(String email) {
        return usersOnMemory.stream().filter(user -> Objects.equals(email, user.getEmailAddress())).findAny();
    }

    @Override
    public Optional<IAuthenticatedUser> findByEmailAddress(String email, String applicationName) {
        return findByEmailAddress(email);
    }

    @Override
    public Optional<IAuthenticatedUser> findByUID(String uid) {
        return usersOnMemory.stream().filter(user -> Objects.equals(uid, user.getUID())).findAny();
    }

    @Override
    public IAuthenticatedUser create(CreateUserRequest createUserRequest, String createdBy) {
        return createUser(createUserRequest.getUsername(), createUserRequest.getUniqueId(), createUserRequest.getFirstname(),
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
            authenticatedUser.setPassword(encoder.encode(bcryptSalt + password));
        }

        usersOnMemory.add(authenticatedUser);

        return authenticatedUser;
    }

    @Override
    public IAuthenticatedUser updateUser(CreateUserRequest createUserRequest, String updatedBy) {
        AuthenticatedUser user = (AuthenticatedUser) usersOnMemory.stream().filter(iAuthenticatedUser ->
                iAuthenticatedUser.getUsername().equals(createUserRequest.getUsername())).findAny().orElseThrow(() ->
                new UserNotFoundException(this.getClass(), "User with username '" + createUserRequest.getUsername() + "' does not exists"));
        user.setName(createUserRequest.getFirstname());
        user.setLastname(createUserRequest.getLastname());
        return user;
    }

    @Override
    public IAuthenticatedUser updatePassword(String username, String oldPassword, String newPassword, String updatedBy) {
        IAuthenticatedUser user = usersOnMemory.stream().filter(iAuthenticatedUser -> iAuthenticatedUser.getUsername().equals(username)).findAny().orElseThrow(() ->
                new UserNotFoundException(this.getClass(), "User with username '" + username + "' does not exists"));

        //Check old password.
        if (!BCrypt.checkpw(bcryptSalt + oldPassword, user.getPassword())) {
            throw new InvalidPasswordException(this.getClass(), "Provided password is incorrect!");
        }

        //Update new password.
        user.setPassword(newPassword);
        return user;
    }

    @Override
    public String getPassword(String username) {
        IAuthenticatedUser user = usersOnMemory.stream().filter(iAuthenticatedUser -> iAuthenticatedUser.getUsername().equals(username)).findAny().orElseThrow(() ->
                new UserNotFoundException(this.getClass(), "User with username '" + username + "' does not exists"));
        return user.getPassword();
    }

    @Override
    public String getPasswordByUid(String uid) {
        IAuthenticatedUser user = usersOnMemory.stream().filter(iAuthenticatedUser -> iAuthenticatedUser.getUID().equals(uid))
                .findAny().orElseThrow(() ->
                        new RuntimeException("User with uid '" + uid + "' does not exists"));
        return user.getPassword();
    }

    @Override
    public Collection<IAuthenticatedUser> findAll() {
        return usersOnMemory;
    }

    @Override
    public Collection<IAuthenticatedUser> findAll(int page, int size) {
        return usersOnMemory.subList(page * size, (page * size) + size);
    }


    @Override
    public boolean deleteUser(String name, String username) {
        return delete(findByUsername(username).orElse(null));
    }

    @Override
    public Set<String> getRoles(String name, String applicationName) {
        return null;
    }

    @Override
    public Optional<IAuthenticatedUser> findByExternalReference(String externalReference) {
        return usersOnMemory.stream().filter(iAuthenticatedUser -> iAuthenticatedUser.getExternalReference().equals(externalReference))
                .findAny();
    }

    @Override
    public boolean delete(IAuthenticatedUser authenticatedUser) {
        return usersOnMemory.remove(authenticatedUser);
    }


    @Override
    public long count() {
        return usersOnMemory.size();
    }
}
