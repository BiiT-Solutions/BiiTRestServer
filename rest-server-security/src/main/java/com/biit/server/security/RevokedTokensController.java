package com.biit.server.security;

import com.biit.utils.pool.BasePool;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class RevokedTokensController {

    private final BasePool<String, Date> revokedElementsPool;

    private final JwtTokenUtil jwtTokenUtil;

    public RevokedTokensController(JwtTokenUtil jwtTokenUtil) {
        revokedElementsPool = new BasePool<>() {
            @Override
            public long getExpirationTime() {
                return jwtTokenUtil.getJwtDuration();
            }

            @Override
            public boolean isDirty(Date element) {
                return false;
            }
        };


        this.jwtTokenUtil = jwtTokenUtil;
    }

    public boolean isRevoked(String token) {
        final Date revocationDate = revokedElementsPool.getElement(jwtTokenUtil.getUserId(token));
        return revocationDate != null && revocationDate.getTime() > jwtTokenUtil.getIssuedDate(token).getTime();
    }

    public void setRevoked(String userId) {
        revokedElementsPool.addElement(new Date(), userId);
    }
}
