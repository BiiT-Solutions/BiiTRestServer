package com.biit.server.rest;

/*-
 * #%L
 * Rest Server Rest Tools
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
