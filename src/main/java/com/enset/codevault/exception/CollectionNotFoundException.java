package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class CollectionNotFoundException extends RuntimeException {

    public CollectionNotFoundException(Long id) {
        super("Collection not found: " + id);
    }
}