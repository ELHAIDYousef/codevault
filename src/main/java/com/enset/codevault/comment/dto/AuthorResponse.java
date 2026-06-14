package com.enset.codevault.comment.dto;

/**
 * @author ELHAID Yousef
 **/
public record AuthorResponse(
        Long id,
        String username,
        String displayName,
        String avatarUrl
) {
}