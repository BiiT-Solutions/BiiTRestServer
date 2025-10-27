package com.biit.server.security.userguard;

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


import jakarta.persistence.Column;

import java.util.Date;

public class UserGuardCode {

    @Column(name = "user_code")
    private String userCode;

    @Column(name = "expiration_time")
    private long expirationTime;

    @Column(name = "creation_time")
    private long creationTime;

    @Column(name = "user_id")
    private String userId;

    public UserGuardCode() {
        this.creationTime = new Date().getTime();
    }

    public UserGuardCode(String userId, String userCode, long expirationTime) {
        this();
        this.userCode = userCode;
        this.userId = userId;
        this.expirationTime = new Date().getTime() + expirationTime;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public long getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(long expirationTime) {
        this.expirationTime = expirationTime;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(long generationTime) {
        this.creationTime = generationTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
