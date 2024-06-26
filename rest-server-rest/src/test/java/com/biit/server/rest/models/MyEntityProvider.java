package com.biit.server.rest.models;

import com.biit.server.providers.ElementProvider;
import org.springframework.stereotype.Service;

@Service
public class MyEntityProvider extends ElementProvider<MyEntity, Long, MyEntityRepository> {


    public MyEntityProvider(MyEntityRepository repository) {
        super(repository);
    }
}
