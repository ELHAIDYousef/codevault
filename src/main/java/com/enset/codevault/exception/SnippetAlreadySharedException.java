package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class SnippetAlreadySharedException extends RuntimeException {

    public SnippetAlreadySharedException(Long id) {
        super("Snippet " + id + " already has an active share link");
    }
}