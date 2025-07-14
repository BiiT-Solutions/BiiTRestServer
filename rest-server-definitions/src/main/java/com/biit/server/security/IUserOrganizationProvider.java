package com.biit.server.security;

import com.biit.server.security.model.IUserOrganization;

import java.util.Collection;

public interface IUserOrganizationProvider<O extends IUserOrganization> {

    /**
     * Return an organizations from its name
     *
     * @param name the name of the organization.
     * @return a user.
     */
    O findByName(String name);

    /**
     * Return all organizations from a user
     *
     * @param username the user to find.
     * @return a user.
     */
    Collection<O> findByUsername(String username);

    /**
     * Return all organizations from a user
     *
     * @param uid the user to find.
     * @return a user.
     */
    Collection<O> findByUserUID(String uid);
}
