package com.biit.server.rest.models;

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
