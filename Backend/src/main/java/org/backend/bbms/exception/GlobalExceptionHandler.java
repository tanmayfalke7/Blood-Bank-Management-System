package org.backend.bbms.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        log.error("Resource not found: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.builder()
                .success(false)
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex, HttpServletRequest request) {
        log.error("Bad request: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.builder()
                .success(false)
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        // Safe null handling for validation messages
        String defaultMessage = "Validation failed";
        if (ex.getBindingResult().hasErrors()) {
            defaultMessage = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        }
        log.error("Validation error: {}", defaultMessage);
        
        ErrorResponse error = ErrorResponse.builder()
                .success(false)
                .message("Validation failed: " + defaultMessage)
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        
        String message = "Data integrity violation occurred";
        
        // Extract user-friendly message from the exception
        if (ex.getMessage() != null) {
            String exMessage = ex.getMessage().toLowerCase();
            
            if (exMessage.contains("duplicate entry") && exMessage.contains("email")) {
                message = "Email address already exists. Please use a different email.";
            } else if (exMessage.contains("duplicate entry") && exMessage.contains("username")) {
                message = "Username already exists. Please choose a different username.";
            } else if (exMessage.contains("duplicate entry") && exMessage.contains("phone")) {
                message = "Phone number already exists. Please use a different phone number.";
            } else if (exMessage.contains("duplicate entry")) {
                message = "This record already exists in the system.";
            } else if (exMessage.contains("foreign key constraint")) {
                message = "Cannot perform this operation due to related data constraints.";
            } else if (exMessage.contains("cannot be null")) {
                message = "Required field is missing. Please provide all required information.";
            }
        }
        
        log.warn("Data integrity violation: {}", message);
        
        ErrorResponse error = ErrorResponse.builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred", ex);
        ErrorResponse error = ErrorResponse.builder()
                .success(false)
                .message("An unexpected error occurred. Please contact support.")
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
