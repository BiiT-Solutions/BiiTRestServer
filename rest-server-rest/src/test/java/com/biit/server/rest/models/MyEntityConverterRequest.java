package com.biit.server.rest.models;

import com.biit.server.converters.models.ConverterRequest;

public class MyEntityConverterRequest extends ConverterRequest<MyEntity> {

    public MyEntityConverterRequest(MyEntity entity) {
        super(entity);
    }
}
