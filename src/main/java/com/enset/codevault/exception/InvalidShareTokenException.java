package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class InvalidShareTokenException extends RuntimeException {

    public InvalidShareTokenException(String token) {
        super("Invalid or expired share token: " + token);
    }
}