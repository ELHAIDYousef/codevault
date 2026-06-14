package com.enset.codevault.snippet.dto;

/**
 * @author ELHAID Yousef
 **/
public record ShareResponse(
        Long snippetId,
        String shareToken,
        String shareUrl
) {
}