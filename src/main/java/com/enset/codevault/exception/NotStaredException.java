package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class NotStaredException extends RuntimeException {

    public NotStaredException(Long snippetId) {
        super("Snippet " + snippetId + " is not starred");
    }
}