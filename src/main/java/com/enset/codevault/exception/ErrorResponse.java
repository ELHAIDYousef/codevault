package com.enset.codevault.exception;

import java.time.LocalDateTime;

/**
 * @author ELHAID Yousef
 **/
public record ErrorResponse(String message, int status, LocalDateTime timestamp) {

    public ErrorResponse(String message, int status) {
        this(message, status, LocalDateTime.now());
    }
}