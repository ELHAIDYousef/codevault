package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException(String message) {
        super(message);
    }
}