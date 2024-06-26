package com.biit.server.rest.models;

import com.biit.server.controller.converters.ElementConverter;
import com.biit.server.converters.ConverterUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class MyEntityConverter extends ElementConverter<MyEntity, MyEntityDTO, MyEntityConverterRequest> {

    @Override
    protected MyEntityDTO convertElement(MyEntityConverterRequest from) {
        final MyEntityDTO MyEntityDTO = new MyEntityDTO();
        BeanUtils.copyProperties(from.getEntity(), MyEntityDTO, ConverterUtils.getNullPropertyNames(from.getEntity()));
        return MyEntityDTO;
    }

    @Override
    public MyEntity reverse(MyEntityDTO to) {
        if (to == null) {
            return null;
        }
        final MyEntity role = new MyEntity();
        BeanUtils.copyProperties(to, role, ConverterUtils.getNullPropertyNames(to));
        return role;
    }
}
