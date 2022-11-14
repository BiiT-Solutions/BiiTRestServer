package com.biit.server.security;

import java.util.Optional;

public interface IAuthenticatedUserProvider {

    Optional<IAuthenticatedUser> findByUsername(String username);

    Optional<IAuthenticatedUser> findByUID(String uniqueId);

    IAuthenticatedUser create(CreateUserRequest createUserRequest);

    void updatePassword(String name, String oldPassword, String newPassword);

    IAuthenticatedUser updateUser(CreateUserRequest request);

    long count();
}
