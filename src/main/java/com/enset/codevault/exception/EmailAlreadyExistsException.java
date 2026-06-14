package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Email already in use: " + email);
    }
}