package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class SnippetNotFoundException extends RuntimeException {

    public SnippetNotFoundException(Long id) {
        super("Snippet not found: " + id);
    }
}