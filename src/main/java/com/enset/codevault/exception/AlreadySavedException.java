package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class AlreadySavedException extends RuntimeException {

    public AlreadySavedException(Long snippetId) {
        super("Snippet " + snippetId + " is already saved");
    }
}