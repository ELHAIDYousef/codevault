package com.enset.codevault.snippet.dto;

/**
 * @author ELHAID Yousef
 **/
public record UserSummaryResponse(
        String username,
        String displayName,
        String avatarUrl
) {
}