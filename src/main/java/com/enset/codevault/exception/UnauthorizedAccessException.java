package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}