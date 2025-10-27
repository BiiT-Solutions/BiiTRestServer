package com.biit.server.security.rest.exceptions;

/*-
 * #%L
 * Rest Server Security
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

import com.biit.logger.ExceptionType;
import com.biit.server.logger.LoggedHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidPasswordException extends LoggedHttpException {
    private static final long serialVersionUID = 7032994901678894370L;

    public InvalidPasswordException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type, HttpStatus.BAD_REQUEST);
    }

    public InvalidPasswordException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.WARNING, HttpStatus.BAD_REQUEST);
    }

    public InvalidPasswordException(Class<?> clazz) {
        this(clazz, "Invalid parameters");
    }

    public InvalidPasswordException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
