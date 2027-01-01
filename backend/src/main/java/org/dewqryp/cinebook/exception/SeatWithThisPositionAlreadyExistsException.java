package org.dewqryp.cinebook.exception;

public class SeatWithThisPositionAlreadyExistsException extends RuntimeException {
    public SeatWithThisPositionAlreadyExistsException(String message) {
        super(message);
    }
}
