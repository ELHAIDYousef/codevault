package com.enset.codevault.user.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Builder
public class UserProfileResponse {

    private Long id;
    private String username;
    private String displayName;
    private String bio;
    private String avatarUrl;
    private List<String> websites;
    private String location;
    private LocalDateTime createdAt;
    private long publicSnippetCount;
    private long totalStarsReceived;
}