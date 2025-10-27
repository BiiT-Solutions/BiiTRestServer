package com.biit.server.logger;

/*-
 * #%L
 * Rest Server DTOs Tools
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
import org.springframework.http.HttpStatus;

public abstract class LoggedException extends RuntimeException {
    private static final long serialVersionUID = -2118048384077287599L;
    private final HttpStatus status;

    public LoggedException(Class<?> clazz, String message, ExceptionType type) {
        this(clazz, message, type, null);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e, ExceptionType type, HttpStatus status) {
        this(clazz, message, type, status);
        ExceptionLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, ExceptionType type, HttpStatus status) {
        super(message);
        this.status = status;
        final String className = clazz.getName();
        switch (type) {
            case INFO:
                ExceptionLogger.info(className, message);
                break;
            case WARNING:
                ExceptionLogger.warning(className, message);
                break;
            case SEVERE:
                ExceptionLogger.severe(className, message);
                break;
            default:
                ExceptionLogger.debug(className, message);
                break;
        }
    }

    public LoggedException(Class<?> clazz, Throwable e, HttpStatus status) {
        this(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e, HttpStatus status) {
        super(message, e);
        this.status = status;
        ExceptionLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, Throwable e) {
        super(e);
        this.status = null;
        ExceptionLogger.errorMessage(clazz, e);
    }

    public LoggedException(Class<?> clazz, String message, Throwable e) {
        super(message, e);
        this.status = null;
        ExceptionLogger.errorMessage(clazz, e);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
