package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class CommentNotFoundException extends RuntimeException {

    public CommentNotFoundException(Long id) {
        super("Comment not found: " + id);
    }
}