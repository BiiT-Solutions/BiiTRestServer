package com.biit.server.security.persistence;


import com.biit.server.security.userguard.UserGuardCode;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface UserGuardCodeRepository extends CrudRepository<UserGuardCode, Integer> {

    UserGuardCode findByUserId(String userId);

    UserGuardCode findByUserCode(String userCode);

    List<UserGuardCode> deleteByExpirationTimeLessThan(long expirationTime);

}
