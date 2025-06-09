package com.biit.server.security;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface IAuthenticatedUserProvider {

    /**
     * Return a user with all granted authorities
     *
     * @param username the user to find.
     * @return a user.
     */
    Optional<IAuthenticatedUser> findByUsername(String username);

    /**
     * Return a user with all granted authorities
     *
     * @param email the user's email.
     * @return a user.
     */
    Optional<IAuthenticatedUser> findByEmailAddress(String email);

    /**
     * Return a user where the granted authorities are referring to a specific application.
     *
     * @param username        the user to find.
     * @param applicationName the application that hosts the group.
     * @return a user.
     */
    Optional<IAuthenticatedUser> findByUsername(String username, String applicationName);

    /**
     * Return a user where the granted authorities are referring to a specific application.
     *
     * @param email           the user's email.
     * @param applicationName the application that hosts the group.
     * @return a user.
     */
    Optional<IAuthenticatedUser> findByEmailAddress(String email, String applicationName);

    Optional<IAuthenticatedUser> findByUID(String uniqueId);

    IAuthenticatedUser create(CreateUserRequest createUserRequest, String createdBy);

    IAuthenticatedUser updatePassword(String username, String oldPassword, String newPassword, String updatedBy);

    String getPassword(String username);

    String getPasswordByUid(String uid);

    IAuthenticatedUser updateUser(CreateUserRequest request, String updatedBy);

    long count();

    Collection<IAuthenticatedUser> findAll();

    Collection<IAuthenticatedUser> findAll(int page, int size);

    boolean deleteUser(String currentUser, String username);

    boolean delete(IAuthenticatedUser authenticatedUser);

    Set<String> getRoles(String username, String applicationName);

    Optional<IAuthenticatedUser> findByExternalReference(String externalReference);
}
