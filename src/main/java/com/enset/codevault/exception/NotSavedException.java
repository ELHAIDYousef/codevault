package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class NotSavedException extends RuntimeException {

    public NotSavedException(Long snippetId) {
        super("Snippet " + snippetId + " is not saved");
    }
}
