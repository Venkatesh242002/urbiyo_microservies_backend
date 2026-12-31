package com.vlr.exception;

import com.vlr.payload.response.ApiResponse;

import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER =
            Logger.getLogger(GlobalExceptionHandler.class.getName());

    // Application-specific HTTP errors
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatus(
            ResponseStatusException exception
    ) {

        int statusCode = exception.getStatusCode().value();

        ApiResponse<Void> response = ApiResponse.failure(
                statusCode,
                exception.getReason() != null
                        ? exception.getReason()
                        : "Request failed",
                "Request failed"
        );

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(response);
    }

    // Request body validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(
            MethodArgumentNotValidException exception
    ) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField() + ": " +
                                error.getDefaultMessage()
                )
                .distinct()
                .collect(Collectors.joining("; "));

        if (message.isBlank()) {
            message = "Request validation failed";
        }

        return buildError(
                HttpStatus.BAD_REQUEST,
                message,
                "Invalid request"
        );
    }

    // Query parameter and method parameter validation errors
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException exception
    ) {

        String message = exception.getConstraintViolations()
                .stream()
                .map(error ->
                        error.getPropertyPath() + ": " +
                                error.getMessage()
                )
                .collect(Collectors.joining("; "));

        return buildError(
                HttpStatus.BAD_REQUEST,
                message,
                "Validation failed"
        );
    }

    // Invalid JSON request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidJson(
            HttpMessageNotReadableException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Request body is missing or contains invalid data.",
                "Invalid request body"
        );
    }

    // Missing request parameter
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(
            MissingServletRequestParameterException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Required parameter is missing: " +
                        exception.getParameterName(),
                "Missing parameter"
        );
    }

    // Database constraint errors
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDatabaseError(
            DataIntegrityViolationException exception
    ) {

        LOGGER.log(
                Level.WARNING,
                "Database constraint violation",
                exception
        );

        return buildError(
                HttpStatus.CONFLICT,
                "The requested data conflicts with an existing record.",
                "Data conflict"
        );
    }

    // Unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralError(
            Exception exception
    ) {

        LOGGER.log(
                Level.SEVERE,
                "Unexpected application error",
                exception
        );

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.",
                "Internal server error"
        );
    }

    // Common error response builder
    private ResponseEntity<ApiResponse<Void>> buildError(
            HttpStatus status,
            String message,
            String title
    ) {

        ApiResponse<Void> response = ApiResponse.failure(
                status.value(),
                message,
                title
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}