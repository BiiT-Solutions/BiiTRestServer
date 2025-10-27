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

import com.biit.rest.exceptions.NotFoundException;
import com.biit.server.logger.RestServerExceptionLogger;
import com.biit.server.security.exceptions.ActionForbiddenByConflictingData;
import com.biit.server.security.exceptions.ActionNotAllowedException;
import com.biit.server.security.exceptions.InvalidUserException;
import com.biit.server.security.rest.exceptions.InvalidPasswordException;
import com.biit.server.security.rest.exceptions.TemporalTokenDoesNotExistsException;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.MethodNotAllowedException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.naming.AuthenticationException;
import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.Map;

public class ServerExceptionControllerAdvice extends ResponseEntityExceptionHandler {
    private static final String REVOCATION_HEADER = "REFRESH_TOKEN_NEEDED";

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Object> notFoundGenericException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse("NOT_FOUND", "element_not_found", ex), HttpStatus.NOT_FOUND);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "message_not_readable", ex), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<Object> handleNullPointer(NullPointerException ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "internal_server_error", ex), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<Object> invalidPasswordException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse("User not found for provided credentials", "invalid_password"), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> userNotFoundException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse("User not found for provided credentials", "invalid_credentials"), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "invalid_parameter", ex), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<Object> invalidParameterException(IllegalArgumentException ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "invalid_parameter", ex), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unknownException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "internal_server_error", ex), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> badRequestException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "bad_request", ex), HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "method_not_allowed", ex), HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> authenticationException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "invalid_credentials", ex), HttpStatus.UNAUTHORIZED);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "unsupported_media_type", ex), HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> accessDeniedException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "access_denied", ex), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UserBlockedException.class)
    public ResponseEntity<Object> userBlockedException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "user_blocked", ex), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InvalidIpException.class)
    public ResponseEntity<Object> invalidIpException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "ip_blocked", ex), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(InvalidMacException.class)
    public ResponseEntity<Object> invalidMacException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "mac_blocked", ex), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<Object> invalidRequestException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "invalid_request", ex), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidJwtException.class)
    public ResponseEntity<Object> invalidJwtException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        // Cannot have message as suggested here:
        // https://stackoverflow.com/questions/32123540/spring-exceptionhandler-and-httpmediatypenotacceptableexception
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodNotAllowedException.class)
    public ResponseEntity<Object> methodNotAllowedException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "method_not_allowed", ex), HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(RevokedJwtException.class)
    public ResponseEntity<Object> revokedJwtException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        final HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(REVOCATION_HEADER, "true");
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "jwt_revoked", ex), responseHeaders, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> dataIntegrityViolationException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass(), ex);
        if (ExceptionUtils.indexOfThrowable(ex, ConstraintViolationException.class) != -1) {
            // exception is or has a cause of type ConstraintViolationException.class
            return new ResponseEntity<>(new ErrorResponse("[" + CustomErrorCodes.CONSTRAINT_VIOLATION.getCode()
                    + "] Database constraint Error: Duplicate key value violates unique constraint.", ex),
                    HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "database_integrity_violation", ex), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ActionNotAllowedException.class)
    public ResponseEntity<Object> actionNotAllowedException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse("You are not allowed to perform this action!", "action_not_allowed", ex), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(UserExpiredException.class)
    public ResponseEntity<Object> userExpiredException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse("User account has expired!", "user_expired", ex), HttpStatus.LOCKED);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<Object> usernameNotFoundException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse("User does not exists!", "not_found", ex), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TemporalTokenDoesNotExistsException.class)
    public ResponseEntity<Object> temporalTokenDoesNotExistsException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "temporal_token_does_not_exists", ex), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidApplicationException.class)
    public ResponseEntity<Object> invalidApplicationException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "invalid_jwt", ex), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InvalidUserException.class)
    public ResponseEntity<Object> invalidUserException(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "user_cannot_be_created", ex), HttpStatus.BAD_REQUEST);
    }


    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException ex, @NotNull final HttpHeaders headers, @NotNull final HttpStatusCode status,
            @NotNull final WebRequest request) {
        final Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            final String fieldName = error.getField();
            final String errorMessage = error.getDefaultMessage();
            if (errorMessage != null) {
                errors.put(fieldName, errorMessage);
            }
        });

        return new ResponseEntity<>(new ErrorResponse(errors.toString(), "input_data_is_invalid"), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ActionForbiddenByConflictingData.class)
    public ResponseEntity<Object> actionForbiddenByConflictingData(Exception ex) {
        RestServerExceptionLogger.errorMessage(this.getClass().getName(), ex);
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), "conflicting_data", ex), HttpStatus.CONFLICT);
    }
}
