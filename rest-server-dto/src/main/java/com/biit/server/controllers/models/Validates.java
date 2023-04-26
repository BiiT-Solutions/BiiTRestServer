package com.biit.server.controllers.models;


import com.biit.server.exceptions.ValidateBadRequestException;

import java.util.Collection;

public interface Validates<T> {
    void validate(T dto) throws ValidateBadRequestException;

    void validate(Collection<T> dtos) throws ValidateBadRequestException;
}
