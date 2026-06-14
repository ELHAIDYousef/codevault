package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException(String username) {
        super("Username already taken: " + username);
    }
}