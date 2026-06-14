package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class UserAlreadyDeactivatedException extends RuntimeException {

    public UserAlreadyDeactivatedException(Long id) {
        super("User " + id + " is already deactivated");
    }
}