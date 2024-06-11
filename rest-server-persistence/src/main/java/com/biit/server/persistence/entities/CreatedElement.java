package com.biit.server.persistence.entities;

import com.biit.database.encryption.SHA512HashGenerator;
import com.biit.database.encryption.StringCryptoConverter;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.Version;

import java.time.LocalDateTime;

@MappedSuperclass
public abstract class CreatedElement extends StorableObject {
    protected static final int MAX_UNIQUE_COLUMN_LENGTH = 190;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Access(AccessType.PROPERTY)
    @Column(name = "created_by")
    @Convert(converter = StringCryptoConverter.class)
    private String createdBy;

    @Column(name = "created_by_hash", length = SHA512HashGenerator.ALGORITHM_LENGTH)
    @Convert(converter = SHA512HashGenerator.class)
    private String createdByHash;

    @Version
    private Integer version;

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
