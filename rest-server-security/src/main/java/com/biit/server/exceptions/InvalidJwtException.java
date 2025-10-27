package com.biit.server.exceptions;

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

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class InvalidJwtException extends LoggedHttpException {
    private static final long serialVersionUID = 7232994921678894330L;

    public InvalidJwtException(Class<?> clazz, String message) {
        super(clazz, message, ExceptionType.INFO, HttpStatus.UNAUTHORIZED);
    }

    public InvalidJwtException(Class<?> clazz, Throwable ex) {
        super(clazz, ex);
    }

    public InvalidJwtException(Class<?> clazz, String message, Throwable ex) {
        super(clazz, message, ex);
    }

    public InvalidJwtException(Class<?> clazz, String message, ExceptionType exceptionType, HttpStatus httpStatus) {
        super(clazz, message, exceptionType, httpStatus);
    }
}
