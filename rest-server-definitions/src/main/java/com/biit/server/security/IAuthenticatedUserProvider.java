package com.biit.server.security;

import com.biit.server.security.model.IAuthenticatedUser;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface IAuthenticatedUserProvider<U extends IAuthenticatedUser> {

    /**
     * Return a user with all granted authorities
     *
     * @param username the user to find.
     * @return a user.
     */
    Optional<U> findByUsername(String username);

    /**
     * Return a user with all granted authorities
     *
     * @param email the user's email.
     * @return a user.
     */
    Optional<U> findByEmailAddress(String email);

    /**
     * Return a user where the granted authorities are referring to a specific application.
     *
     * @param username        the user to find.
     * @param applicationName the application that hosts the group.
     * @return a user.
     */
    Optional<U> findByUsername(String username, String applicationName);

    /**
     * Return a user where the granted authorities are referring to a specific application.
     *
     * @param email           the user's email.
     * @param applicationName the application that hosts the group.
     * @return a user.
     */
    Optional<U> findByEmailAddress(String email, String applicationName);

    Optional<U> findByUID(String uniqueId);

    U create(CreateUserRequest createUserRequest, String createdBy);

    U updatePassword(String username, String oldPassword, String newPassword, String updatedBy);

    String getPassword(String username);

    String getPasswordByUid(String uid);

    U updateUser(CreateUserRequest request, String updatedBy);

    long count();

    Collection<U> findAll();

    Collection<U> findAll(int page, int size);

    boolean deleteUser(String currentUser, String username);

    boolean delete(IAuthenticatedUser authenticatedUser);

    Set<String> getRoles(String username, String applicationName);

    Optional<U> findByExternalReference(String externalReference);
}
