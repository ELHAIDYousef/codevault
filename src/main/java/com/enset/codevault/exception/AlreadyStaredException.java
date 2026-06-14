package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class AlreadyStaredException extends RuntimeException {

    public AlreadyStaredException(Long snippetId) {
        super("Snippet " + snippetId + " is already starred");
    }
}