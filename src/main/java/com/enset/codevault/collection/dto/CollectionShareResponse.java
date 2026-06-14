package com.enset.codevault.collection.dto;

/**
 * @author ELHAID Yousef
 **/
public record CollectionShareResponse(
        Long collectionId,
        String shareToken,
        String shareUrl
) {
}