package com.biit.server.security;

import java.util.Optional;

public interface IAuthenticatedUserProvider {

    Optional<IAuthenticatedUser> findByUsername(String username);

    Optional<IAuthenticatedUser> findByUID(String uniqueId);

    IAuthenticatedUser create(CreateUserRequest createUserRequest);
}
