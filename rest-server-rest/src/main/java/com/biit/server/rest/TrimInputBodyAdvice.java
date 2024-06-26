package com.biit.server.rest;

import com.biit.server.rest.logger.RestLogger;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Objects;

/**
 * This class trims all input on a DTO that is used as a RequestBody on a SimpleService rest class.
 */
@RestControllerAdvice
public class TrimInputBodyAdvice implements RequestBodyAdvice {
    private static final String BIIT_PACKAGES = "com.biit";

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return methodParameter.getContainingClass().getPackage().getName().startsWith(BIIT_PACKAGES)
                && methodParameter.hasParameterAnnotation(RequestBody.class);
        //return true;
    }


    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                           Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
        return inputMessage;
    }


    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                Class<? extends HttpMessageConverter<?>> converterType) {
        final Field[] declaredFields = body.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            if (Objects.nonNull(field)) {
                if (field.getType().equals(String.class)) {
                    try {
                        if (field.get(body) != null) {
                            field.setAccessible(true);
                            if (!Objects.equals((field.get(body)), ((String) field.get(body)).trim())) {
                                RestLogger.warning(this.getClass(), "Removing undesired whitespaces on '{}' from '{}' in '{}'.",
                                        (field.get(body)), field.getName(), body.getClass());

                                field.set(body, ((String) field.get(body)).trim());
                            }
                        }
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        return body;
    }


    @Override
    public Object handleEmptyBody(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                  Class<? extends HttpMessageConverter<?>> converterType) {
        return null;
    }
}
