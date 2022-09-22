package com.biit.server.converters.models;


import com.biit.server.exceptions.ValidateBadRequestException;

public interface Validates<T> {
    void validate(T dto) throws ValidateBadRequestException;
}
