package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class CannotReplyToReplyException extends RuntimeException {

    public CannotReplyToReplyException() {
        super("Cannot reply to a reply — max depth is 1 level");
    }
}