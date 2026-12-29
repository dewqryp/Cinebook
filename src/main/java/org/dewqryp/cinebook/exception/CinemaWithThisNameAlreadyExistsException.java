package org.dewqryp.cinebook.exception;

public class CinemaWithThisNameAlreadyExistsException extends RuntimeException {
    public CinemaWithThisNameAlreadyExistsException(String message) {
        super(message);
    }
}
