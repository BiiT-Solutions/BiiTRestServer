package com.biit.server.rest.models;

import com.biit.server.controller.ElementController;
import org.springframework.stereotype.Controller;

@Controller
public class MyEntityController extends ElementController<MyEntity, Long, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter> {


    protected MyEntityController(MyEntityProvider provider, MyEntityConverter converter) {
        super(provider, converter);
    }

    @Override
    protected MyEntityConverterRequest createConverterRequest(MyEntity myEntity) {
        return new MyEntityConverterRequest(myEntity);
    }
}
