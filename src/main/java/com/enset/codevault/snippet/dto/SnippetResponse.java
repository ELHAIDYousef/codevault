package com.enset.codevault.snippet.dto;

import com.enset.codevault.common.enums.Visibility;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Builder
public class SnippetResponse {

    private Long id;
    private String title;
    private String description;
    private String code;
    private String language;
    private Visibility visibility;
    private String shareToken;
    private List<String> tags;
    private UserSummaryResponse owner;
    private int starCount;
    private int viewCount;
    private int commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}