package com.biit.server.security.userguard.persistence.jpa;


import com.biit.server.security.userguard.persistence.IUserGuardRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OnDatabaseRepository extends CrudRepository<UserGuardCode, Integer>, IUserGuardRepository<UserGuardCode> {

}
