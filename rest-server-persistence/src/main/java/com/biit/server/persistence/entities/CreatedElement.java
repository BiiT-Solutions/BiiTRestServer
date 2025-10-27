package com.biit.server.persistence.entities;

/*-
 * #%L
 * Rest Server Persistence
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

import com.biit.database.encryption.SHA512HashGenerator;
import com.biit.database.encryption.StringCryptoConverter;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.Version;

import java.io.Serial;
import java.time.LocalDateTime;

@MappedSuperclass
public abstract class CreatedElement extends StorableObject {

    @Serial
    private static final long serialVersionUID = 608109505805150509L;

    protected static final int MAX_UNIQUE_COLUMN_LENGTH = 190;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Access(AccessType.PROPERTY)
    @Column(name = "created_by")
    @Convert(converter = StringCryptoConverter.class)
    private String createdBy;

    @Column(name = "created_by_hash", length = SHA512HashGenerator.ALGORITHM_LENGTH)
    @Convert(converter = SHA512HashGenerator.class)
    private String createdByHash;

    @Access(AccessType.PROPERTY)
    @Column(name = "updated_by")
    @Convert(converter = StringCryptoConverter.class)
    private String updatedBy;

    @Column(name = "updated_by_hash", length = SHA512HashGenerator.ALGORITHM_LENGTH)
    @Convert(converter = SHA512HashGenerator.class)
    private String updatedByHash;

    @Access(AccessType.PROPERTY)
    @Column(name = "created_on")
    @Convert(converter = StringCryptoConverter.class)
    private String createdOn;

    //Created on an organization.
    @Column(name = "created_on_hash", length = SHA512HashGenerator.ALGORITHM_LENGTH)
    @Convert(converter = SHA512HashGenerator.class)
    private String createdOnHash;

    @Version
    private Integer version;

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        this.createdByHash = createdBy;
    }

    public String getCreatedByHash() {
        return createdByHash;
    }

    public void setCreatedByHash(String createdByHash) {
        this.createdByHash = createdByHash;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        this.updatedByHash = updatedBy;
    }

    public String getUpdatedByHash() {
        return updatedByHash;
    }

    public void setUpdatedByHash(String updatedByHash) {
        this.updatedByHash = updatedByHash;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(String createdOn) {
        this.createdOn = createdOn;
        this.createdOnHash = createdOn;
    }

    public String getCreatedOnHash() {
        return createdOnHash;
    }

    public void setCreatedOnHash(String createdOn) {
        this.createdOnHash = createdOn;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public void populateHash() {
        setCreatedByHash(getCreatedBy());
        setCreatedOnHash(getCreatedOn());
        setUpdatedByHash(getUpdatedBy());
    }
}
