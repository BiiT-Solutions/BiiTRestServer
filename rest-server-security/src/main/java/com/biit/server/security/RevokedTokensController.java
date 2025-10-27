package com.biit.server.security;

/*-
 * #%L
 * Rest Server Security
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
