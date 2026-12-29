package org.dewqryp.cinebook.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EmailInUseException.class)
    public ResponseEntity<ErrorResponse> handleEmailInUseException(EmailInUseException e, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponse("Email in use", e.getMessage(), HttpStatus.CONFLICT.value(), request.getRequestURI()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(UserNotFoundException e, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponse("User not found", e.getMessage(), HttpStatus.NOT_FOUND.value(), request.getRequestURI()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MovieNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMovieNotFoundException(MovieNotFoundException e, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponse("Movie not found", e.getMessage(), HttpStatus.NOT_FOUND.value(), request.getRequestURI()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IncorrectPasswordException.class)
    public ResponseEntity<ErrorResponse> handleIncorrectPasswordException(IncorrectPasswordException e, HttpServletRequest request) {
        return new ResponseEntity<>(new ErrorResponse("Incorrect password", e.getMessage(), HttpStatus.BAD_REQUEST.value(), request.getRequestURI()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream().map(error -> error.getField() + ": " + error.getDefaultMessage()).findFirst().orElse("Validation failed");

        return ResponseEntity.badRequest().body(new ErrorResponse("Validation error", message, HttpStatus.BAD_REQUEST.value(), request.getRequestURI()));
    }
}
