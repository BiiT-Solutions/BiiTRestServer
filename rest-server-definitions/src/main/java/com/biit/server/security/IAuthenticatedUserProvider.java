package com.biit.server.security;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface IAuthenticatedUserProvider {

    Optional<IAuthenticatedUser> findByUsername(String username);

    Optional<IAuthenticatedUser> findByUID(String uniqueId);

    IAuthenticatedUser create(CreateUserRequest createUserRequest);

    void updatePassword(String name, String oldPassword, String newPassword);

    IAuthenticatedUser updateUser(CreateUserRequest request);

    long count();

    Collection<IAuthenticatedUser> findAll();

    boolean deleteUser(String currentUser, String username);

    boolean delete(IAuthenticatedUser authenticatedUser);

    Set<String> getRoles(String username, String organizationName, String application);
}
