package com.biit.server.rest.models;

import com.biit.server.controller.ElementController;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import org.springframework.stereotype.Controller;

@Controller
public class MyEntityController extends ElementController<MyEntity, Long, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter> {


    protected MyEntityController(MyEntityProvider provider, MyEntityConverter converter,
                                 IUserOrganizationProvider<? extends IUserOrganization> userOrganizationProvider) {
        super(provider, converter, userOrganizationProvider);
    }

    @Override
    protected MyEntityConverterRequest createConverterRequest(MyEntity myEntity) {
        return new MyEntityConverterRequest(myEntity);
    }
}
