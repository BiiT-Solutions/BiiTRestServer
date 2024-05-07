package com.biit.server.security;

import com.biit.server.security.exceptions.ActionNotAllowedException;

import java.util.UUID;

/**
 * Checks extra permissions that cannot be controlled with basic Spring security.
 */
public interface ISecurityController {

    /**
     * Checks if a user has at least one required role to perform an action. Used for backend service roles where
     * applicationName and backend service name are equals.
     *
     * @param jwtUserName   user logged in.
     * @param userToCheck   user to read data from.
     * @param requiredRoles roles needed to perform the action.
     */
    void checkIfCanSeeUserData(String jwtUserName, UUID userToCheck, String... requiredRoles)
            throws ActionNotAllowedException;

    /**
     * Checks if a user has at least one required role to perform an action. Is using current application for roles.
     *
     * @param applicationName the application where the roles must be checked.
     * @param jwtUserName     user logged in.
     * @param userToCheck     user to read data from.
     * @param requiredRoles   roles needed to perform the action.
     */
    void checkIfCanSeeUserData(String applicationName, String jwtUserName, UUID userToCheck, String... requiredRoles)
            throws ActionNotAllowedException;

    /**
     * Checks if a user has at least one required role to perform an action.
     *
     * @param backendServiceName the backend service where the roles are obtained.
     * @param applicationName    the application where the roles must be checked.
     * @param jwtUserName        user logged in.
     * @param userToCheck        user to read data from.
     * @param requiredRoles      roles needed to perform the action.
     */
    void checkIfCanSeeUserData(String applicationName, String backendServiceName, String jwtUserName, UUID userToCheck, String... requiredRoles)
            throws ActionNotAllowedException;
}
