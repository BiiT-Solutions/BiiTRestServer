package com.biit.server.persistence.entities;

import jakarta.persistence.MappedSuperclass;

import java.io.Serial;
import java.io.Serializable;

//Implements serializable that is needed for using Cache.
@MappedSuperclass
public abstract class StorableObject implements Serializable {
    @Serial
    private static final long serialVersionUID = -1970793809414070930L;
}
