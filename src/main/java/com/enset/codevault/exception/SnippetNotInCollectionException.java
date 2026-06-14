package com.enset.codevault.exception;

/**
 * @author ELHAID Yousef
 **/
public class SnippetNotInCollectionException extends RuntimeException {

    public SnippetNotInCollectionException(Long snippetId, Long collectionId) {
        super("Snippet " + snippetId + " is not in collection " + collectionId);
    }
}