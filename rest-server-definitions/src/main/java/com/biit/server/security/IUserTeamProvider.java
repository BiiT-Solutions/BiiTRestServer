package com.biit.server.security;

import com.biit.server.security.model.IUserTeam;

import java.util.Collection;

public interface IUserTeamProvider<T extends IUserTeam> {

    Collection<T> findByUser(String userUuid);

    Collection<T> findByOrganization(String organizationName);

    T assign(String teamName, String organizationName, String... userNames);
}
