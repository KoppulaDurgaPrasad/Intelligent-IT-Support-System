
package com.itsupport.backend.exception;

import com.itsupport.backend.dto.response.ApiResponse;

import jakarta.validation.ConstraintViolationException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(
            ResourceNotFoundException exception
    ) {

        return buildError(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }


    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateResource(
            DuplicateResourceException exception
    ) {

        return buildError(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }


    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(
            BadRequestException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }


    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(
            UnauthorizedException exception
    ) {

        return buildError(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
    }


    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(
            ForbiddenException exception
    ) {

        return buildError(
                HttpStatus.FORBIDDEN,
                exception.getMessage()
        );
    }


    @ExceptionHandler(InvalidTicketStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidTicketStatus(
            InvalidTicketStatusException exception
    ) {

        return buildError(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }


    @ExceptionHandler(MLServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleMLServiceException(
            MLServiceException exception
    ) {

        log.warn("ML service operation failed.");

        return buildError(
                HttpStatus.SERVICE_UNAVAILABLE,
                "ML service is temporarily unavailable"
        );
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>>
    handleValidationException(
            MethodArgumentNotValidException exception
    ) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        exception.getBindingResult()
                .getGlobalErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                error.getObjectName(),
                                error.getDefaultMessage()
                        )
                );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        "Validation failed",
                        errors
                ));
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>>
    handleConstraintViolation(
            ConstraintViolationException exception
    ) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getConstraintViolations()
                .forEach(violation ->
                        errors.put(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        "Constraint validation failed",
                        errors
                ));
    }


    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>>
    handleMethodValidation(
            HandlerMethodValidationException exception
    ) {

        if (exception.isForReturnValue()) {

            log.error("Controller return value validation failed.");

            return buildError(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "An unexpected server error occurred"
            );
        }

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Request parameter validation failed"
        );
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidJson(
            HttpMessageNotReadableException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Invalid request body or unsupported field value"
        );
    }


    @ExceptionHandler(
            MissingServletRequestParameterException.class
    )
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(
            MissingServletRequestParameterException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Missing required parameter: "
                        + exception.getParameterName()
        );
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: "
                        + exception.getName()
        );
    }


    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(
            DataIntegrityViolationException exception
    ) {

        log.warn("Database integrity constraint violation.");

        return buildError(
                HttpStatus.CONFLICT,
                "The operation conflicts with existing database records"
        );
    }


    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(
            AuthenticationException exception
    ) {

        return buildError(
                HttpStatus.UNAUTHORIZED,
                "Authentication failed"
        );
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            AccessDeniedException exception
    ) {

        return buildError(
                HttpStatus.FORBIDDEN,
                "You do not have permission to perform this operation"
        );
    }


    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEndpointNotFound(
            NoResourceFoundException exception
    ) {

        return buildError(
                HttpStatus.NOT_FOUND,
                "Requested endpoint not found"
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnsupportedMethod(
            HttpRequestMethodNotSupportedException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(exception.getHeaders())
                .body(ApiResponse.error(
                        "HTTP method is not supported for this endpoint"
                ));
    }


    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .headers(exception.getHeaders())
                .body(ApiResponse.error(
                        "Unsupported request content type"
                ));
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(
            Exception exception
    ) {

        log.error(
                "Unexpected server error: {}",
                exception.getClass().getSimpleName()
        );

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred"
        );
    }


    private ResponseEntity<ApiResponse<Void>> buildError(
            HttpStatus status,
            String message
    ) {

        return ResponseEntity
                .status(status)
                .body(ApiResponse.<Void>error(message));
    }
}
