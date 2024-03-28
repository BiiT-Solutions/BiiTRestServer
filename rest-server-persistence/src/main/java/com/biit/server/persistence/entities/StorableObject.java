package com.biit.server.persistence.entities;

import jakarta.persistence.MappedSuperclass;

import java.io.Serializable;

//Implements serializable that is needed for using Cache.
@MappedSuperclass
public class StorableObject implements Serializable {
}
