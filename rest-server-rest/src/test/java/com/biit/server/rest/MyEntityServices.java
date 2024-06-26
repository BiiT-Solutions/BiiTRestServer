package com.biit.server.rest;

import com.biit.server.rest.models.MyEntity;
import com.biit.server.rest.models.MyEntityController;
import com.biit.server.rest.models.MyEntityConverter;
import com.biit.server.rest.models.MyEntityConverterRequest;
import com.biit.server.rest.models.MyEntityDTO;
import com.biit.server.rest.models.MyEntityProvider;
import com.biit.server.rest.models.MyEntityRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/my-entities")
public class MyEntityServices extends ElementServices<MyEntity, Long, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter, MyEntityController> {

    protected MyEntityServices(MyEntityController controller) {
        super(controller);
    }
}
