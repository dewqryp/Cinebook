package org.dewqryp.cinebook.exception;

import java.time.LocalDateTime;

public record ErrorResponse(LocalDateTime timestamp, String error, String message, int status, String path) {
    public ErrorResponse(String error, String message, int status, String path) {
        this(LocalDateTime.now(), error, message, status, path);
    }
}
