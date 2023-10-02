package com.biit.server.controller.converters;


import com.biit.server.converters.models.ConverterRequest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public abstract class ElementConverter<F, T, R extends ConverterRequest<F>> implements IElementConverter<F, T, R> {

    protected abstract T convertElement(R from);

    public T convert(R from) {
        if (from == null || !from.hasEntity()) {
            return null;
        }
        return convertElement(from);
    }

    @Override
    public List<T> convertAll(Collection<R> from) {
        if (from == null) {
            return new ArrayList<>();
        }
        return from.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public List<F> reverseAll(Collection<T> to) {
        if (to == null) {
            return new ArrayList<>();
        }
        return to.stream().map(this::reverse).collect(Collectors.toList());
    }
}
